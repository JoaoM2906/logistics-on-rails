package transport.app;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import transport.calc.ConflictResolutionDecision;
import transport.calc.ConflictResolutionResult;
import transport.calc.FullTimetable;
import transport.calc.SegmentConflict;
import transport.calc.SegmentTimetableEntry;
import transport.calc.TimetableService;
import transport.calc.TrafficSimulator;
import transport.calc.TrainStartRequest;
import transport.domain.infrastructure.RailLine;
import transport.domain.memory.MemoryDb;
import transport.domain.operations.Route;
import transport.domain.operations.Train;

/**
 * Application service (façade) used by the UI.
 *
 * Responsibilities:
 * - Provide read-only access to domain objects (trains, routes, etc.) for UI.
 * - Orchestrate timetable building and traffic simulation.
 * - Keep the last simulation result so the dashboard can show real KPIs.
 *
 * No JavaFX imports here: pure application logic.
 */
public class SchedulingAppService {

    /** Common formatter for UI dates, e.g. 21-Nov-2025 09:25 */
    private static final DateTimeFormatter UI_DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    private final MemoryDb db;
    private final TimetableService timetableService;
    private final TrafficSimulator trafficSimulator;

    // --- state of last simulation (for dashboard) ---
    private ConflictResolutionResult lastSimulationResult;
    private LocalDateTime lastSimulationRunAt;

    public SchedulingAppService(MemoryDb db,
                                TimetableService timetableService,
                                TrafficSimulator trafficSimulator) {
        if (db == null) {
            throw new IllegalArgumentException("db must not be null");
        }
        if (timetableService == null) {
            throw new IllegalArgumentException("timetableService must not be null");
        }
        if (trafficSimulator == null) {
            throw new IllegalArgumentException("trafficSimulator must not be null");
        }
        this.db = db;
        this.timetableService = timetableService;
        this.trafficSimulator = trafficSimulator;
    }

    // ---------------------------------------------------------------------------
    // Basic queries for UI
    // ---------------------------------------------------------------------------

    /**
     * Returns all trains defined in the domain model (shallow copy).
     */
    public List<Train> listAllTrains() {
        return new ArrayList<Train>(db.findAllTrains());
    }

    /**
     * Helper so UI screens can format dates consistently.
     */
    public String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "-";
        }
        return UI_DATETIME_FORMATTER.format(dateTime);
    }

    // ---------------------------------------------------------------------------
    // Traffic simulation
    // ---------------------------------------------------------------------------

    /**
     * Runs the traffic simulator for the given requests and stores the result
     * as "last simulation" so the dashboard can show KPIs.
     */
    public ConflictResolutionResult simulateTraffic(List<TrainStartRequest> requests) {
        if (requests == null) {
            throw new IllegalArgumentException("requests must not be null");
        }

        ConflictResolutionResult result = trafficSimulator.simulate(requests);

        // guardar para o dashboard
        this.lastSimulationResult = result;
        this.lastSimulationRunAt = LocalDateTime.now();

        return result;
    }

    /**
     * Returns the last simulation result (may be null if no simulation was run yet).
     */
    public ConflictResolutionResult getLastSimulationResult() {
        return lastSimulationResult;
    }

    /**
     * Returns the instant when the last simulation was executed
     * (may be null if no simulation was run yet).
     */
    public LocalDateTime getLastSimulationRunAt() {
        return lastSimulationRunAt;
    }

    // ---------------------------------------------------------------------------
    // Dashboard KPIs – high-level API used directly by DashboardView
    // ---------------------------------------------------------------------------

    /**
     * Aggregated KPIs used by the Dashboard (left column).
     *
     * All values are based on the last simulation. If no simulation has
     * been executed yet, everything is zero / null.
     */
    public DashboardStats getDashboardStatsForToday() {
        DashboardStats stats = new DashboardStats();

        if (lastSimulationResult == null) {
            // default zeros / nulls
            stats.setTrainsScheduledToday(0);
            stats.setConflictsDetected(0);
            stats.setAverageDelayMinutes(0L);
            stats.setLastSimulationRunAt(null);
            stats.setTrainsSimulated(0);
            stats.setRailLinesUsed(0);
            return stats;
        }

        LocalDate today = LocalDate.now();

        List<FullTimetable> timetables = lastSimulationResult.getFinalTimetables();

        // --- trains scheduled today (by first departure date of timetable) ---
        int trainsToday = 0;
        for (int i = 0; i < timetables.size(); i++) {
            FullTimetable ft = timetables.get(i);
            List<SegmentTimetableEntry> segs = ft.getSegmentEntries();
            if (segs.isEmpty()) {
                continue;
            }
            SegmentTimetableEntry first = segs.get(0);
            LocalDateTime dep = first.getDepartureTime();
            if (dep != null && dep.toLocalDate().equals(today)) {
                trainsToday++;
            }
        }

        // --- conflicts detected (original) ---
        int conflictsDetected = lastSimulationResult.getOriginalConflicts().size();

        // --- delays (from decisions) ---
        long totalDelayMinutes = 0L;
        int delayedTrainsCount = 0;

        List<ConflictResolutionDecision> decisions = lastSimulationResult.getDecisions();
        for (int i = 0; i < decisions.size(); i++) {
            ConflictResolutionDecision d = decisions.get(i);
            if (d.getDelay() != null) {
                long mins = d.getDelay().toMinutes();
                if (mins > 0L) {
                    totalDelayMinutes += mins;
                    delayedTrainsCount++;
                }
            }
        }

        long avgDelayMinutes = 0L;
        if (delayedTrainsCount > 0) {
            avgDelayMinutes = totalDelayMinutes / delayedTrainsCount;
        }

        // --- trains simulated & distinct rail lines used ---
        int trainsSimulated = timetables.size();
        int railLinesUsed = countDistinctRailLinesUsed(timetables);

        stats.setTrainsScheduledToday(trainsToday);
        stats.setConflictsDetected(conflictsDetected);
        stats.setAverageDelayMinutes(avgDelayMinutes);
        stats.setLastSimulationRunAt(lastSimulationRunAt);
        stats.setTrainsSimulated(trainsSimulated);
        stats.setRailLinesUsed(railLinesUsed);

        return stats;
    }

    // === Convenience getters used directly in DashboardView ====================

    public int getLastSimulationTrainsScheduledToday() {
        return getDashboardStatsForToday().getTrainsScheduledToday();
    }

    public int getLastSimulationConflicts() {
        return getDashboardStatsForToday().getConflictsDetected();
    }

    public long getLastSimulationAverageDelayMinutes() {
        return getDashboardStatsForToday().getAverageDelayMinutes();
    }

    public String getLastSimulationRunAtFormatted() {
        DashboardStats stats = getDashboardStatsForToday();
        LocalDateTime dt = stats.getLastSimulationRunAt();
        if (dt == null) {
            return "-";
        }
        return formatDateTime(dt);
    }

    public int getLastSimulationTrainsSimulated() {
        return getDashboardStatsForToday().getTrainsSimulated();
    }

    public int getLastSimulationRailLinesUsed() {
        return getDashboardStatsForToday().getRailLinesUsed();
    }

    // ---------------------------------------------------------------------------
    // Optional: Upcoming trains DTO (if you quiseres usar no futuro)
    // ---------------------------------------------------------------------------

    /**
     * Builds a list of "upcoming train" rows for a dashboard table based on
     * the last simulation result. If there is no last simulation, the list
     * is empty.
     *
     * (At the moment o teu DashboardView constrói as rows sozinho; este método
     * fica aqui caso queiras simplificar esse código no futuro.)
     */
    public List<UpcomingTrainInfo> getUpcomingTrainsForDashboard() {
        List<UpcomingTrainInfo> rows = new ArrayList<UpcomingTrainInfo>();

        if (lastSimulationResult == null) {
            return rows;
        }

        List<TrainDelayInfo> trainDelays = computeTrainDelays(lastSimulationResult.getDecisions());
        List<FullTimetable> timetables = lastSimulationResult.getFinalTimetables();

        for (int i = 0; i < timetables.size(); i++) {
            FullTimetable ft = timetables.get(i);
            List<SegmentTimetableEntry> segs = ft.getSegmentEntries();
            if (segs.isEmpty()) {
                continue;
            }

            SegmentTimetableEntry first = segs.get(0);
            SegmentTimetableEntry last = segs.get(segs.size() - 1);

            Train train = first.getTrain();
            Route route = train.getRoute();

            String trainId = String.valueOf(train.getId());
            String routeName =
                    (route != null && route.getName() != null) ? route.getName() : "Unknown route";

            String operatorName = "?";
            if (train.getOperator() != null) {
                if (train.getOperator().getShortName() != null) {
                    operatorName = train.getOperator().getShortName();
                } else if (train.getOperator().getName() != null) {
                    operatorName = train.getOperator().getName();
                }
            }

            String departure = formatDateTime(first.getDepartureTime());
            String eta = formatDateTime(last.getArrivalTime());

            long delayMinutes = findDelayMinutesForTrain(trainDelays, train.getId());
            String status = (delayMinutes <= 0L)
                    ? "On time"
                    : "Delayed " + delayMinutes + " min";

            rows.add(new UpcomingTrainInfo(
                    trainId,
                    routeName,
                    operatorName,
                    departure,
                    eta,
                    status
            ));
        }

        return rows;
    }

    // ---------------------------------------------------------------------------
    // helpers
    // ---------------------------------------------------------------------------

    private int countDistinctRailLinesUsed(List<FullTimetable> timetables) {
        List<Long> seenIds = new ArrayList<Long>();
        for (int i = 0; i < timetables.size(); i++) {
            FullTimetable ft = timetables.get(i);
            List<SegmentTimetableEntry> segs = ft.getSegmentEntries();
            for (int j = 0; j < segs.size(); j++) {
                SegmentTimetableEntry se = segs.get(j);
                RailLine line = se.getRailLine();
                if (line == null) {
                    continue;
                }
                long id = line.getId();
                if (!containsLong(seenIds, id)) {
                    seenIds.add(id);
                }
            }
        }
        return seenIds.size();
    }

    private boolean containsLong(List<Long> list, long value) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).longValue() == value) {
                return true;
            }
        }
        return false;
    }

    /**
     * Computes a list of TrainDelayInfo with total delay per train based on
     * the conflict resolution decisions.
     */
    private List<TrainDelayInfo> computeTrainDelays(List<ConflictResolutionDecision> decisions) {
        List<TrainDelayInfo> delays = new ArrayList<TrainDelayInfo>();
        for (int i = 0; i < decisions.size(); i++) {
            ConflictResolutionDecision d = decisions.get(i);
            if (d.getDelay() == null) {
                continue;
            }
            long mins = d.getDelay().toMinutes();
            if (mins <= 0L) {
                continue;
            }

            long trainId = d.getDelayedTrain().getId();
            TrainDelayInfo existing = findTrainDelayInfo(delays, trainId);
            if (existing == null) {
                delays.add(new TrainDelayInfo(trainId, mins));
            } else {
                existing.totalDelayMinutes += mins;
            }
        }
        return delays;
    }

    private TrainDelayInfo findTrainDelayInfo(List<TrainDelayInfo> list, long trainId) {
        for (int i = 0; i < list.size(); i++) {
            TrainDelayInfo info = list.get(i);
            if (info.trainId == trainId) {
                return info;
            }
        }
        return null;
    }

    private long findDelayMinutesForTrain(List<TrainDelayInfo> list, long trainId) {
        TrainDelayInfo info = findTrainDelayInfo(list, trainId);
        if (info == null) {
            return 0L;
        }
        return info.totalDelayMinutes;
    }

    // ---------------------------------------------------------------------------
    // Small DTOs
    // ---------------------------------------------------------------------------

    /**
     * Aggregated KPIs for the dashboard.
     */
    public static class DashboardStats {

        private int trainsScheduledToday;
        private int conflictsDetected;
        private long averageDelayMinutes;
        private LocalDateTime lastSimulationRunAt;
        private int trainsSimulated;
        private int railLinesUsed;

        public int getTrainsScheduledToday() {
            return trainsScheduledToday;
        }

        public void setTrainsScheduledToday(int trainsScheduledToday) {
            this.trainsScheduledToday = trainsScheduledToday;
        }

        public int getConflictsDetected() {
            return conflictsDetected;
        }

        public void setConflictsDetected(int conflictsDetected) {
            this.conflictsDetected = conflictsDetected;
        }

        public long getAverageDelayMinutes() {
            return averageDelayMinutes;
        }

        public void setAverageDelayMinutes(long averageDelayMinutes) {
            this.averageDelayMinutes = averageDelayMinutes;
        }

        public LocalDateTime getLastSimulationRunAt() {
            return lastSimulationRunAt;
        }

        public void setLastSimulationRunAt(LocalDateTime lastSimulationRunAt) {
            this.lastSimulationRunAt = lastSimulationRunAt;
        }

        public int getTrainsSimulated() {
            return trainsSimulated;
        }

        public void setTrainsSimulated(int trainsSimulated) {
            this.trainsSimulated = trainsSimulated;
        }

        public int getRailLinesUsed() {
            return railLinesUsed;
        }

        public void setRailLinesUsed(int railLinesUsed) {
            this.railLinesUsed = railLinesUsed;
        }
    }

    /**
     * Row model for an "upcoming trains" table.
     */
    public static class UpcomingTrainInfo {

        private final String trainId;
        private final String routeName;
        private final String operatorName;
        private final String departureTime;
        private final String eta;
        private final String status;

        public UpcomingTrainInfo(String trainId,
                                 String routeName,
                                 String operatorName,
                                 String departureTime,
                                 String eta,
                                 String status) {
            this.trainId = trainId;
            this.routeName = routeName;
            this.operatorName = operatorName;
            this.departureTime = departureTime;
            this.eta = eta;
            this.status = status;
        }

        public String getTrainId() {
            return trainId;
        }

        public String getRouteName() {
            return routeName;
        }

        public String getOperatorName() {
            return operatorName;
        }

        public String getDepartureTime() {
            return departureTime;
        }

        public String getEta() {
            return eta;
        }

        public String getStatus() {
            return status;
        }
    }

    /**
     * Internal helper to accumulate delay per train id
     * (not exposed directly to UI).
     */
    private static class TrainDelayInfo {

        private final long trainId;
        private long totalDelayMinutes;

        private TrainDelayInfo(long trainId, long totalDelayMinutes) {
            this.trainId = trainId;
            this.totalDelayMinutes = totalDelayMinutes;
        }
    }
}