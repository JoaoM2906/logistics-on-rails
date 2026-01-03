package transport.calc;

import transport.calc.model.PhysicalSegment;
import transport.domain.TrainSchedule;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class TrafficScheduler {

    private final PhysicsEngine physicsEngine;

    // Map<SegmentID, List<OccupancyInterval>>
    private static final Map<Long, List<TimeInterval>> trackOccupancy = new HashMap<>();

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public TrafficScheduler(PhysicsEngine physicsEngine) {
        this.physicsEngine = physicsEngine;
    }

    public TrainSchedule scheduleTrain(long trainId, List<PhysicalSegment> routeSegments, LocalDateTime departureTime) {
        TrainSchedule schedule = new TrainSchedule((int) trainId); // se TrainSchedule só aceitar int, mantém cast aqui
        LocalDateTime currentTime = departureTime;

        double myTrainLength = physicsEngine.getTrainRepository().getTrainLengthMeters((int) trainId);
        System.out.println("   [DEBUG] Train " + trainId + " Length: " + myTrainLength + "m");

        schedule.addStop("Start", currentTime, currentTime);

        for (PhysicalSegment seg : routeSegments) {

            double travelMinutes = physicsEngine.calculateTravelTime((int) trainId, seg);
            long travelNanos = (long) (travelMinutes * 60 * 1_000_000_000L);

            LocalDateTime tentativeEnter = currentTime;
            LocalDateTime tentativeExit = currentTime.plusNanos(travelNanos);

            while (!isTrackFree(seg, tentativeEnter, tentativeExit, myTrainLength)) {

                LocalDateTime nextFreeTime = getNextFreeTime(seg.getSegmentId(), tentativeEnter);

                System.out.println("   [Conflict] Segment " + seg.getSegmentId()
                    + " busy until " + nextFreeTime.format(TIME_FMT));
                System.out.println("   [Action] Train " + trainId + " waits.");

                // ✅ salto direto para quando fica livre (+ buffer)
                tentativeEnter = nextFreeTime.plusSeconds(30);
                tentativeExit = tentativeEnter.plusNanos(travelNanos);
                currentTime = tentativeEnter;
            }

            reserveTrack(seg.getSegmentId(), tentativeEnter, tentativeExit);

            currentTime = tentativeExit;
            schedule.addStop("End of Segment " + seg.getSegmentId(), tentativeEnter, tentativeExit);
        }

        return schedule;
    }

    private boolean isTrackFree(PhysicalSegment segment, LocalDateTime start, LocalDateTime end, double trainLength) {
        List<TimeInterval> occupations = trackOccupancy.getOrDefault(segment.getSegmentId(), new ArrayList<>());

        int overlapping = 0;
        for (TimeInterval interval : occupations) {
            if (isOverlapping(start, end, interval.start, interval.end)) {
                overlapping++;
            }
        }

        boolean fitsInSiding = segment.hasSiding() && (segment.getSidingLengthMeters() >= trainLength);

        if (fitsInSiding) {
            return overlapping < 2; // “quase double line”
        }
        return overlapping == 0; // single line hard block
    }

    private LocalDateTime getNextFreeTime(long segmentId, LocalDateTime desiredStart) {
        List<TimeInterval> occupations = trackOccupancy.getOrDefault(segmentId, new ArrayList<>());
        LocalDateTime best = desiredStart;

        for (TimeInterval interval : occupations) {
            if (interval.end.isAfter(best) && interval.start.isBefore(desiredStart.plusSeconds(1))) {
                best = interval.end;
            }
        }
        return best;
    }

    private void reserveTrack(long segmentId, LocalDateTime start, LocalDateTime end) {
        trackOccupancy.putIfAbsent(segmentId, new ArrayList<>());
        trackOccupancy.get(segmentId).add(new TimeInterval(start, end));
        trackOccupancy.get(segmentId).sort(Comparator.comparing(i -> i.start));

        System.out.println("Reservation: Train locked Seg " + segmentId
            + " [" + start.format(TIME_FMT) + " - " + end.format(TIME_FMT) + "]");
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
