package transport.calc;

import transport.domain.LineSegment;
import transport.domain.TrainSchedule;
import transport.domain.TopologyRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter; // <--- Importante
import java.util.*;

public class TrafficScheduler {

    private final PhysicsEngine physicsEngine;
    // In-memory registry of all track reservations
    private static final Map<Integer, List<TimeInterval>> trackOccupancy = new HashMap<>();

    // Formatador para os logs ficarem bonitos
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public TrafficScheduler(TopologyRepository topologyRepo, PhysicsEngine physicsEngine) {
        this.physicsEngine = physicsEngine;
    }

    /**
     * Schedules a train ensuring no collisions occur.
     * @param routeSegments The ACTUAL path calculated by RoutePlanner.
     */
    public TrainSchedule scheduleTrain(int trainId, List<LineSegment> routeSegments, LocalDateTime departureTime) {
        TrainSchedule schedule = new TrainSchedule(trainId);
        LocalDateTime currentTime = departureTime;

        // Add start point
        schedule.addStop("Start", currentTime, currentTime);

        for (LineSegment seg : routeSegments) {

            // 1. Calculate Travel Time (Physics)
            double travelMinutes = physicsEngine.calculateTravelTime(trainId, seg);
            long travelNanos = (long) (travelMinutes * 60 * 1_000_000_000);

            // 2. Optimistic Timing
            LocalDateTime tentativeEnter = currentTime;
            LocalDateTime tentativeExit = currentTime.plusNanos(travelNanos);

            // 3. CONFLICT RESOLUTION
            while (!isTrackFree(seg, tentativeEnter, tentativeExit)) {

                LocalDateTime nextFreeTime = getNextFreeTime(seg.getId(), tentativeEnter);

                // LOG FORMATADO
                System.out.println("   [Conflict] Segment " + seg.getId() + " is busy until " + nextFreeTime.format(TIME_FMT));
                System.out.println("   [Action] Train " + trainId + " will wait at previous station.");

                tentativeEnter = nextFreeTime.plusSeconds(30);
                tentativeExit = tentativeEnter.plusNanos(travelNanos);
                currentTime = tentativeEnter;
            }

            // 4. Reserve
            reserveTrack(seg.getId(), tentativeEnter, tentativeExit);

            // 5. Move Forward
            currentTime = tentativeExit;
            schedule.addStop("End of Segment " + seg.getId(), tentativeEnter, tentativeExit);
        }

        return schedule;
    }

    // --- Helper Methods ---

    private boolean isTrackFree(LineSegment segment, LocalDateTime start, LocalDateTime end) {
        List<TimeInterval> occupations = trackOccupancy.getOrDefault(segment.getId(), new ArrayList<>());
        int overlappingTrains = 0;

        for (TimeInterval interval : occupations) {
            if (isOverlapping(start, end, interval.start, interval.end)) {
                overlappingTrains++;
            }
        }

        if (segment.hasSiding()) {
            return overlappingTrains < 2; // Siding = Linha Dupla
        } else {
            return overlappingTrains == 0; // Sem Siding = Linha Única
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

        // LOG FORMATADO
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