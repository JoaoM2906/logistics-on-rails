package transport.calc;

import transport.calc.model.PhysicalSegment;
import transport.domain.TrainSchedule;
import transport.domain.TrainSchedule.EventType;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class TrafficScheduler {

    // Global registry of track occupancy: SegmentID -> List of [Start, End]
    private final Map<Long, List<TimeInterval>> trackOccupancyRegistry = new HashMap<>();
    private final PhysicsEngine physicsEngine;

    public TrafficScheduler(PhysicsEngine physicsEngine) {
        this.physicsEngine = physicsEngine;
    }

    /**
     * Schedules a train from start to finish based on physical constraints and traffic.
     */
    public TrainSchedule scheduleTrain(int trainId, List<PhysicalSegment> routePath, LocalDateTime plannedDeparture) {
        TrainSchedule schedule = new TrainSchedule(trainId);
        LocalDateTime currentClock = plannedDeparture;

        // Add initial departure event
        if (!routePath.isEmpty()) {
            schedule.addEvent(routePath.get(0).getFromFacilityId(), currentClock, EventType.DEPART, "Origin");
        }

        for (PhysicalSegment segment : routePath) {
            // 1. Calculate realistic travel time based on physics
            double travelMinutes = physicsEngine.calculateTravelTime(trainId, segment);
            long travelSeconds = (long) (travelMinutes * 60);

            // 2. Find next available slot on this segment
            LocalDateTime entryTime = currentClock;
            LocalDateTime exitTime = entryTime.plusSeconds(travelSeconds);

            // Check for conflicts
            while (!isSegmentAvailable(segment, entryTime, exitTime)) {
                // CONFLICT DETECTED!
                // Action: Must WAIT at previous station (fromFacilityId)
                // We advance entry time by 1 minute and retry (simple heuristic)
                entryTime = entryTime.plusMinutes(1);
                exitTime = entryTime.plusSeconds(travelSeconds);
            }

            // 3. Did we have to wait?
            if (entryTime.isAfter(currentClock)) {
                long waitMinutes = ChronoUnit.MINUTES.between(currentClock, entryTime);
                schedule.addConflictResolution(
                    "Facility " + segment.getFromFacilityId(),
                    "Traffic on segment " + segment.getSegmentId(),
                    waitMinutes
                );
                // Record the WAIT event
                schedule.addEvent(segment.getFromFacilityId(), entryTime, EventType.WAIT, "Crossing delay");
            }

            // 4. Book the segment
            bookSegment(segment.getSegmentId(), entryTime, exitTime);

            // 5. Advance clock and record passing
            currentClock = exitTime;
            schedule.addEvent(segment.getToFacilityId(), currentClock, EventType.PASS, "End of Segment " + segment.getSegmentId());
        }

        // Final event fix-up
        if (!schedule.getEvents().isEmpty()) {
            // Change last PASS to ARRIVE
            // (In a real app, you'd access the list and modify the last element type)
            schedule.addEvent(
                routePath.get(routePath.size()-1).getToFacilityId(),
                currentClock,
                EventType.ARRIVE,
                "Destination Reached"
            );
        }

        return schedule;
    }

    /**
     * Checks if a segment has capacity for a new train in the given interval.
     */
    private boolean isSegmentAvailable(PhysicalSegment segment, LocalDateTime start, LocalDateTime end) {
        List<TimeInterval> bookings = trackOccupancyRegistry.getOrDefault(segment.getSegmentId(), new ArrayList<>());

        int overlapCount = 0;
        for (TimeInterval interval : bookings) {
            if (interval.overlaps(start, end)) {
                overlapCount++;
            }
        }

        // --- CAPACITY LOGIC ---
        // Basic Capacity: Number of tracks
        int capacity = segment.getNumTracks();

        // Siding Logic: If single track BUT has siding, capacity effectively doubles for crossing
        // (Assuming train fits, which we skip for MVP simplicity, or check TrainLength vs SidingLength)
        if (segment.isSingleTrack() && segment.hasSiding()) {
            capacity = 2;
        }

        return overlapCount < capacity;
    }

    private void bookSegment(long segmentId, LocalDateTime start, LocalDateTime end) {
        trackOccupancyRegistry.computeIfAbsent(segmentId, k -> new ArrayList<>())
            .add(new TimeInterval(start, end));
    }

    // --- HELPER CLASS ---
    private static class TimeInterval {
        final LocalDateTime start;
        final LocalDateTime end;

        TimeInterval(LocalDateTime start, LocalDateTime end) {
            this.start = start;
            this.end = end;
        }

        boolean overlaps(LocalDateTime otherStart, LocalDateTime otherEnd) {
            return start.isBefore(otherEnd) && end.isAfter(otherStart);
        }
    }
}