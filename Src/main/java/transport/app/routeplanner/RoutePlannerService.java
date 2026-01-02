package transport.app.routeplanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import transport.domain.infrastructure.Station;
import transport.domain.memory.MemoryDb;
import transport.domain.operations.Freight;
import transport.domain.operations.Route;
import transport.domain.operations.RouteStop;
import transport.domain.operations.RouteStopKind;
import transport.domain.operations.Train;

/**
 * Application service for USLP08 (Route Planner).
 *
 * MVP behaviour:
 * - The plan uses the selected Route's scheduled stops (sequence of stations).
 * - For the selected freights:
 *   - LOAD all freights at the first station.
 *   - UNLOAD all freights at the last station.
 */
public class RoutePlannerService {

    private final MemoryDb db;

    public RoutePlannerService(MemoryDb db) {
        if (db == null) throw new IllegalArgumentException("db must not be null");
        this.db = db;
    }

    /**
     * Builds a RoutePlan from route stops in MemoryDb.
     * (For DB version you'll swap this logic to use UspL08Repository.fnPlan().)
     */
    public RoutePlan buildPlan(Route route, List<Freight> freights) {
        if (route == null) throw new IllegalArgumentException("route must not be null");
        if (freights == null) throw new IllegalArgumentException("freights must not be null");

        List<RouteStop> stops = getOrderedStops(route.getId());

        // if no stops -> return empty plan (RoutePlan only takes stops)
        if (stops.isEmpty()) {
            return new RoutePlan((int) route.getId(), route.getName(), Collections.emptyList());
        }

        RouteStop first = stops.get(0);
        RouteStop last = stops.get(stops.size() - 1);

        List<String> freightLabels = summarizeFreights(freights);

        List<RoutePlanStop> planStops = new ArrayList<>();

        for (RouteStop rs : stops) {
            Station st = rs.getStation();
            String stName = (st == null) ? "(unknown station)" : st.getName();

            List<String> loads = new ArrayList<>();
            List<String> unloads = new ArrayList<>();

            if (rs.getSequenceNumber() == first.getSequenceNumber()) {
                loads.addAll(freightLabels);
            }
            if (rs.getSequenceNumber() == last.getSequenceNumber()) {
                unloads.addAll(freightLabels);
            }

            planStops.add(new RoutePlanStop(rs.getSequenceNumber(), stName, loads, unloads));
        }

        // RoutePlan has ONLY (routeId, routeName, stops)
        return new RoutePlan((int) route.getId(), route.getName(), planStops);
    }

    /**
     * Assigns a route to the trains linked to the selected freights.
     */
    public void assignRouteToFreights(Route route, List<Freight> freights) {
        if (route == null) throw new IllegalArgumentException("route must not be null");
        if (freights == null) throw new IllegalArgumentException("freights must not be null");

        for (Freight f : freights) {
            if (f == null) continue;
            Train t = f.getTrain();
            if (t != null) {
                t.setRoute(route);
            }
        }
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    private List<RouteStop> getOrderedStops(long routeId) {
        List<RouteStop> all = db.findRouteStopsByRouteId(routeId);

        // Prefer SCHEDULED stops if they exist.
        List<RouteStop> scheduled = new ArrayList<>();
        for (RouteStop rs : all) {
            if (rs != null && rs.getKind() == RouteStopKind.SCHEDULED) {
                scheduled.add(rs);
            }
        }

        List<RouteStop> chosen = scheduled.isEmpty() ? all : scheduled;

        List<RouteStop> ordered = new ArrayList<>(chosen);
        ordered.sort(new Comparator<RouteStop>() {
            @Override
            public int compare(RouteStop a, RouteStop b) {
                if (a == null && b == null) return 0;
                if (a == null) return 1;
                if (b == null) return -1;
                return Integer.compare(a.getSequenceNumber(), b.getSequenceNumber());
            }
        });

        return ordered;
    }

    private static List<String> summarizeFreights(List<Freight> freights) {
        List<String> out = new ArrayList<>();
        for (Freight f : freights) {
            if (f == null) continue;

            StringBuilder sb = new StringBuilder();
            sb.append("F").append(f.getId());

            String desc = f.getDescription();
            if (desc != null && !desc.trim().isEmpty()) {
                sb.append(" - ").append(desc.trim());
            }

            out.add(sb.toString());
        }
        return out;
    }
}
