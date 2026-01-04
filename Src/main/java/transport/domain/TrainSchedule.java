package transport.domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TrainSchedule {
    private final int trainId;
    private final List<ScheduleEvent> events = new ArrayList<>();
    private final List<ConflictResolution> conflicts = new ArrayList<>();

    public TrainSchedule(int trainId) {
        this.trainId = trainId;
    }

    public int getTrainId() { return trainId; }

    /**
     * Records an event at a specific facility (station/junction)
     */
    public void addEvent(long facilityId, LocalDateTime time, EventType type, String note) {
        events.add(new ScheduleEvent(facilityId, time, type, note));
    }

    /**
     * Records a conflict resolution (waiting for crossing)
     */
    public void addConflictResolution(String location, String reason, long durationMinutes) {
        conflicts.add(new ConflictResolution(location, reason, durationMinutes));
    }

    public List<ScheduleEvent> getEvents() { return events; }
    public List<ConflictResolution> getConflicts() { return conflicts; }

    public void printSchedule() {
        System.out.println("=== TRAIN SCHEDULE FOR ID " + trainId + " ===");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");

        if (!conflicts.isEmpty()) {
            System.out.println("--- RESOLVED CONFLICTS ---");
            for (ConflictResolution c : conflicts) {
                System.out.printf(" * At %s: %s (%d min delay)\n", c.location, c.reason, c.durationMinutes);
            }
            System.out.println("--------------------------");
        }

        for (ScheduleEvent e : events) {
            System.out.printf("Facility ID: %-5d | Time: %s | Type: %-5s | Note: %s\n",
                e.facilityId, e.time.format(fmt), e.type, e.note);
        }
        System.out.println("==============================================");
    }

    // --- INNER CLASSES ---

    public enum EventType {
        DEPART, // Initial departure
        ARRIVE, // Final arrival
        PASS,   // Passing a station/junction
        WAIT    // Waiting (for crossing or schedule)
    }

    public static class ScheduleEvent {
        public final long facilityId;
        public final LocalDateTime time;
        public final EventType type;
        public final String note;

        public ScheduleEvent(long facilityId, LocalDateTime time, EventType type, String note) {
            this.facilityId = facilityId;
            this.time = time;
            this.type = type;
            this.note = note == null ? "" : note;
        }
    }

    public static class ConflictResolution {
        public final String location;
        public final String reason;
        public final long durationMinutes;

        public ConflictResolution(String location, String reason, long durationMinutes) {
            this.location = location;
            this.reason = reason;
            this.durationMinutes = durationMinutes;
        }
    }
}