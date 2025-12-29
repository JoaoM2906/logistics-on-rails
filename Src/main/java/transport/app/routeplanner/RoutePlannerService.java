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
 *
 * This satisfies the acceptance criteria: show the ordered stations and which freights
 * are loaded/unloaded along the route.
 */
public class RoutePlannerService {

    private final MemoryDb db;

    public RoutePlannerService(MemoryDb db) {
        if (db == null) {
            throw new IllegalArgumentException("db must not be null");
        }
        this.db = db;
    }

    public RoutePlan buildPlan(Route route, List<Freight> freights) {
        if (route == null) {
            throw new IllegalArgumentException("route must not be null");
        }
        if (freights == null) {
            throw new IllegalArgumentException("freights must not be null");
        }

        List<RouteStop> stops = getOrderedStops(route.getId());
        if (stops.isEmpty()) {
            // No stops -> empty plan but still include route and freights.
            return new RoutePlan(route.getId(), route.getName(), summarizeFreights(freights),
                    Collections.<RoutePlanStop>emptyList());
        }

        RouteStop first = stops.get(0);
        RouteStop last = stops.get(stops.size() - 1);

        List<String> freightLabels = summarizeFreights(freights);

        List<RoutePlanStop> planStops = new ArrayList<RoutePlanStop>();
        int i;
        for (i = 0; i < stops.size(); i++) {
            RouteStop rs = stops.get(i);
            Station st = rs.getStation();
            String stName = (st == null) ? "(unknown station)" : st.getName();

            List<String> loads = new ArrayList<String>();
            List<String> unloads = new ArrayList<String>();

            if (rs.getSequenceNumber() == first.getSequenceNumber()) {
                // LOAD at first stop
                loads.addAll(freightLabels);
            }
            if (rs.getSequenceNumber() == last.getSequenceNumber()) {
                // UNLOAD at last stop
                unloads.addAll(freightLabels);
            }

            planStops.add(new RoutePlanStop(rs.getSequenceNumber(), stName, loads, unloads));
        }

        return new RoutePlan(route.getId(), route.getName(), freightLabels, planStops);
    }

    /**
     * Assigns a route to the trains linked to the selected freights.
     */
    public void assignRouteToFreights(Route route, List<Freight> freights) {
        if (route == null) {
            throw new IllegalArgumentException("route must not be null");
        }
        if (freights == null) {
            throw new IllegalArgumentException("freights must not be null");
        }

        int i;
        for (i = 0; i < freights.size(); i++) {
            Freight f = freights.get(i);
            if (f == null) {
                continue;
            }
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
        List<RouteStop> scheduled = new ArrayList<RouteStop>();
        int i;
        for (i = 0; i < all.size(); i++) {
            RouteStop rs = all.get(i);
            if (rs != null && rs.getKind() == RouteStopKind.SCHEDULED) {
                scheduled.add(rs);
            }
        }
        List<RouteStop> chosen = scheduled.isEmpty() ? all : scheduled;

        // Sort by sequenceNumber ASC
        List<RouteStop> ordered = new ArrayList<RouteStop>(chosen);
        Collections.sort(ordered, new Comparator<RouteStop>() {
            public int compare(RouteStop a, RouteStop b) {
                if (a == null && b == null) {
                    return 0;
                }
                if (a == null) {
                    return 1;
                }
                if (b == null) {
                    return -1;
                }
                return a.getSequenceNumber() - b.getSequenceNumber();
            }
        });
        return ordered;
    }

    private static List<String> summarizeFreights(List<Freight> freights) {
        List<String> out = new ArrayList<String>();
        int i;
        for (i = 0; i < freights.size(); i++) {
            Freight f = freights.get(i);
            if (f == null) {
                continue;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("F").append(f.getId());
            if (f.getDescription() != null && !f.getDescription().trim().isEmpty()) {
                sb.append(" - ").append(f.getDescription().trim());
            }
            out.add(sb.toString());
        }
        return out;
    }
}
