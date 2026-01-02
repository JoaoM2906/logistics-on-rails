package transport.calc;

import transport.domain.LineSegment;
import transport.domain.TrainSchedule;
import transport.domain.TopologyRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class TrafficScheduler {

    private final PhysicsEngine physicsEngine;

    // In-memory registry of all track reservations
    // Map<SegmentID, List<OccupancyInterval>>
    private static final Map<Integer, List<TimeInterval>> trackOccupancy = new HashMap<>();

    // Formatter for clean logs (e.g., 08:05:00)
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public TrafficScheduler(TopologyRepository topologyRepo, PhysicsEngine physicsEngine) {
        this.physicsEngine = physicsEngine;
    }

    /**
     * Schedules a train ensuring no collisions occur.
     * Checks if the train fits physically in sidings for crossing.
     * * @param routeSegments The ACTUAL path calculated by RoutePlanner.
     */
    public TrainSchedule scheduleTrain(int trainId, List<LineSegment> routeSegments, LocalDateTime departureTime) {
        TrainSchedule schedule = new TrainSchedule(trainId);
        LocalDateTime currentTime = departureTime;

        // 1. GET TRAIN LENGTH FROM DB
        // We need to know the length to check if it fits in sidings
        double myTrainLength = physicsEngine.getTrainRepository().getTrainLengthMeters(trainId);
        System.out.println("   [DEBUG] Train " + trainId + " Length: " + myTrainLength + "m");

        // Add start point
        schedule.addStop("Start", currentTime, currentTime);

        for (LineSegment seg : routeSegments) {

            // 2. Calculate Travel Time (Physics based on Mass/Power)
            double travelMinutes = physicsEngine.calculateTravelTime(trainId, seg);
            long travelNanos = (long) (travelMinutes * 60 * 1_000_000_000);

            // 3. Optimistic Timing (Ideal scenario)
            LocalDateTime tentativeEnter = currentTime;
            LocalDateTime tentativeExit = currentTime.plusNanos(travelNanos);

            // 4. CONFLICT RESOLUTION (Smart Wait)
            // Check if track is free considering the train length vs siding length
            while (!isTrackFree(seg, tentativeEnter, tentativeExit, myTrainLength)) {

                // Find when the conflict is resolved
                LocalDateTime nextFreeTime = getNextFreeTime(seg.getId(), tentativeEnter);

                System.out.println("   [Conflict] Segment " + seg.getId() + " is busy until " + nextFreeTime.format(TIME_FMT));
                System.out.println("   [Action] Train " + trainId + " will wait at previous station.");

                // Update start time (+ 30 seconds safety buffer)
                tentativeEnter = nextFreeTime.plusSeconds(30);
                tentativeExit = tentativeEnter.plusNanos(travelNanos);

                // We wait at the previous station/node, so clock moves forward
                currentTime = tentativeEnter;
            }

            // 5. Reserve the Track
            reserveTrack(seg.getId(), tentativeEnter, tentativeExit);

            // 6. Move Forward (Update current clock to arrival at next node)
            currentTime = tentativeExit;
            schedule.addStop("End of Segment " + seg.getId(), tentativeEnter, tentativeExit);
        }

        return schedule;
    }

    // --- Helper Methods ---

    /**
     * Checks if a segment is free.
     * Implements logic for Single Line vs Double Line (Siding).
     * Validates if the train physically fits in the siding.
     */
    private boolean isTrackFree(LineSegment segment, LocalDateTime start, LocalDateTime end, double trainLength) {
        List<TimeInterval> occupations = trackOccupancy.getOrDefault(segment.getId(), new ArrayList<>());

        int overlappingTrains = 0;

        for (TimeInterval interval : occupations) {
            if (isOverlapping(start, end, interval.start, interval.end)) {
                overlappingTrains++;
            }
        }

        // --- PHYSICAL VALIDATION ---
        // 1. Does the segment have a Siding?
        // 2. Is the Siding long enough for this specific train?
        boolean fitsInSiding = segment.hasSiding() && (segment.getSidingLength() >= trainLength);

        if (fitsInSiding) {
            // Siding exists AND train fits -> Treated as Double Line (Allows Crossing)
            // We allow up to 2 trains in this segment simultaneously
            return overlappingTrains < 2;
        } else {
            // No Siding OR Train is too long -> Treated as Single Line (Full Block)
            // We allow only 0 trains (must be empty)

            if (segment.hasSiding() && !fitsInSiding && overlappingTrains > 0) {
                // Optional Debug: Log why we are blocking despite having a siding
                // System.out.println("   [Physics] Train too long for Siding (" + trainLength + "m > " + segment.getSidingLength() + "m). Blocked.");
            }

            return overlappingTrains == 0;
        }
    }

    private LocalDateTime getNextFreeTime(int segmentId, LocalDateTime desiredStart) {
        List<TimeInterval> occupations = trackOccupancy.getOrDefault(segmentId, new ArrayList<>());
        LocalDateTime bestTime = desiredStart;

        for (TimeInterval interval : occupations) {
            if (interval.end.isAfter(bestTime) && interval.start.isBefore(desiredStart.plusSeconds(1))) {
                bestTime = interval.end;
            }
        }
        return bestTime;
    }

    private void reserveTrack(int segmentId, LocalDateTime start, LocalDateTime end) {
        trackOccupancy.putIfAbsent(segmentId, new ArrayList<>());
        trackOccupancy.get(segmentId).add(new TimeInterval(start, end));
        trackOccupancy.get(segmentId).sort(Comparator.comparing(i -> i.start));

        System.out.println("Reservation: Train locked Seg " + segmentId + " [" + start.format(TIME_FMT) + " - " + end.format(TIME_FMT) + "]");
    }

    private boolean isOverlapping(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    private static class TimeInterval {
        LocalDateTime start;
        LocalDateTime end;
        TimeInterval(LocalDateTime s, LocalDateTime e) { this.start = s; this.end = e; }
    }
}