package transport.app;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;


import transport.calc.ConflictResolutionDecision;
import transport.calc.ConflictResolutionResult;
import transport.calc.FullTimetable;
import transport.calc.TimetableService;
import transport.calc.TrafficSimulator;
import transport.calc.TrainStartRequest;
import transport.domain.infrastructure.LineSegment;
import transport.domain.infrastructure.RailLine;
import transport.domain.memory.MemoryDb;
import transport.domain.operations.Route;
import transport.domain.operations.Train;
import transport.domain.operations.Freight;
import transport.domain.operations.RouteStop;
import transport.domain.operations.RouteStopKind;
import transport.app.routeplanner.RoutePlan;
import transport.app.routeplanner.RoutePlannerService;

/**
 * Application service (façade) used by the UI.
 *
 * Responsibilities:
 * - Provide read-only access to domain objects (trains, routes, etc.) for UI.
 * - Orchestrate timetable building and traffic simulation.
 * - Keep the last simulation result so the dashboard can show real KPIs.
 */
public class SchedulingAppService {

    private static final DateTimeFormatter DASHBOARD_TIME_FORMATTER =
        DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm", Locale.ENGLISH);

    private final MemoryDb db;
    private final TimetableService timetableService;
    private final TrafficSimulator trafficSimulator;
    private final RoutePlannerService routePlannerService;



    // --- state of last simulation (for dashboard) ---
    private ConflictResolutionResult lastSimulationResult;
    private LocalDateTime lastSimulationRunAt;
    private Route selectedRoute;
    // last train ids updated by the last call to assignRouteToFreights
    private java.util.Set<Long> lastAssignedTrainIds = new java.util.HashSet<>();
    // train ids referenced in the most recently generated Route Planner plan (USLP08)
    private java.util.Set<Long> lastPlannedFreightTrainIds = new java.util.HashSet<>();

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
        this.routePlannerService = new RoutePlannerService(db);
    }

    // ---------------------------------------------------------------------------
    // Basic queries for UI
    // ---------------------------------------------------------------------------

    public List<Train> listAllTrains() {
        return new ArrayList<Train>(db.findAllTrains());
    }

    public List<Route> listAllRoutes() {
        return new ArrayList<Route>(db.findAllRoutes());
    }
    public List<Freight> listAllFreights() {
        return new ArrayList<Freight>(db.findAllFreights());
    }

    public List<RouteStop> listRouteStopsByRouteId(long routeId) {
        // Prefer scheduled stops if available; fall back to any stop.
        List<RouteStop> all = db.findRouteStopsByRouteId(routeId);
        List<RouteStop> scheduled = new ArrayList<RouteStop>();
        for (RouteStop rs : all) {
            if (rs.getKind() == RouteStopKind.SCHEDULED) {
                scheduled.add(rs);
            }
        }
        if (!scheduled.isEmpty()) {
            return scheduled;
        }
        return all;
    }

    /**
     * Builds the Route Planner (USLP08) plan: sequence of stations + load/unload actions.
     */
    public RoutePlan buildRoutePlan(Route route, List<Freight> freights) {
        return routePlannerService.buildPlan(route, freights);
    }

    /**
     * Assigns the given route to the trains associated with the selected freights.
     */
    public void assignRouteToFreights(Route route, List<Freight> freights) {
        routePlannerService.assignRouteToFreights(route, freights);
        // record which trains were updated by this operation so other views can use it
        java.util.Set<Long> updated = new java.util.HashSet<>();
        if (freights != null) {
            for (Freight f : freights) {
                if (f != null && f.getTrain() != null) {
                    updated.add(f.getTrain().getId());
                }
            }
        }
        // replace the lastAssignedTrainIds with the set of updated trains from freights
        this.lastAssignedTrainIds = updated;
    }

    /**
     * Assigns the given route to the explicitly selected trains.
     */
    public void assignRouteToTrains(Route route, List<transport.domain.operations.Train> trains) {
        if (route == null) {
            throw new IllegalArgumentException("route must not be null");
        }
        java.util.Set<Long> updated = new java.util.HashSet<>();
        if (trains != null) {
            for (transport.domain.operations.Train t : trains) {
                if (t != null) {
                    t.setRoute(route);
                    updated.add(t.getId());
                }
            }
        }
        // add to existing lastAssignedTrainIds set so we preserve previous updates from freights
        this.lastAssignedTrainIds.addAll(updated);
    }

    public java.util.Set<Long> getLastAssignedTrainIds() {
        return new java.util.HashSet<>(this.lastAssignedTrainIds);
    }

    /**
     * Returns the set of train ids referenced in the most recent Route Planner (USLP08) plan.
     * This helps USLP09 show the trains that were visible in the Route Planner, even when
     * they were not assigned a route.
     */
    public java.util.Set<Long> getLastPlannedFreightTrainIds() {
        return new java.util.HashSet<>(this.lastPlannedFreightTrainIds);
    }

    /**
     * Stores the set of train ids referenced when generating a Route Planner plan (USLP08).
     */
    public void setLastPlannedFreightTrainIds(java.util.Set<Long> ids) {
        if (ids == null) {
            this.lastPlannedFreightTrainIds.clear();
        } else {
            this.lastPlannedFreightTrainIds = new java.util.HashSet<>(ids);
        }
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
    // Dashboard helper methods (KPIs)
    // ---------------------------------------------------------------------------

    public String getLastSimulationRunAtFormatted() {
        if (lastSimulationRunAt == null) {
            return "Never";
        }
        return lastSimulationRunAt.format(DASHBOARD_TIME_FORMATTER);
    }

    /**
     * Trains scheduled "today" in the last simulation.
     * We consider "today" = date (LocalDate) of the lastSimulationRunAt.
     */
    public int getLastSimulationTrainsScheduledToday() {
        if (lastSimulationResult == null || lastSimulationRunAt == null) {
            return 0;
        }
        LocalDateTime ref = lastSimulationRunAt;
        java.time.LocalDate refDate = ref.toLocalDate();

        int count = 0;
        for (FullTimetable ft : lastSimulationResult.getFinalTimetables()) {
            if (ft.getSegmentEntries().isEmpty()) {
                continue;
            }
            LocalDateTime dep = ft.getSegmentEntries().get(0).getDepartureTime();
            if (dep != null && dep.toLocalDate().equals(refDate)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Number of original conflicts detected in the last simulation.
     */
    public int getLastSimulationConflicts() {
        if (lastSimulationResult == null) {
            return 0;
        }
        return lastSimulationResult.getOriginalConflicts().size();
    }

    /**
     * Average delay (in minutes) per delayed train in last simulation.
     */
    public long getLastSimulationAverageDelayMinutes() {
        if (lastSimulationResult == null) {
            return 0L;
        }
        List<ConflictResolutionDecision> decisions = lastSimulationResult.getDecisions();
        if (decisions.isEmpty()) {
            return 0L;
        }

        long totalMinutes = 0L;
        int count = 0;
        for (ConflictResolutionDecision d : decisions) {
            if (d.getDelay() != null) {
                long m = d.getDelay().toMinutes();
                if (m > 0) {
                    totalMinutes += m;
                    count++;
                }
            }
        }
        if (count == 0) {
            return 0L;
        }
        return totalMinutes / count;
    }

    /**
     * Number of trains for which a timetable was produced in last simulation.
     */
    public int getLastSimulationTrainsSimulated() {
        if (lastSimulationResult == null) {
            return 0;
        }
        return lastSimulationResult.getFinalTimetables().size();
    }

    /**
     * Number of distinct rail lines used across all segments in last simulation.
     */
    public int getLastSimulationRailLinesUsed() {
        if (lastSimulationResult == null) {
            return 0;
        }
        Set<Long> lines = new HashSet<Long>();

        for (FullTimetable ft : lastSimulationResult.getFinalTimetables()) {
            for (var se : ft.getSegmentEntries()) {
                LineSegment seg = se.getLineSegment();
                if (seg != null && seg.getRailLine() != null) {
                    long lineId = seg.getRailLine().getId();
                    lines.add(lineId);
                }
            }
        }
        return lines.size();
    }


    public void setSelectedRoute(Route route) {
        this.selectedRoute = route;
    }

    public Route getSelectedRoute() {
        return selectedRoute;
    }




}
