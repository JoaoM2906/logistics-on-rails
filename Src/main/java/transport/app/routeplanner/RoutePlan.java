package transport.app.routeplanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Result model for USLP08.
 *
 * A RoutePlan contains:
 * - the selected route
 * - the selected freights (as display strings)
 * - the ordered list of stops with load/unload actions.
 */
public class RoutePlan {

    private final long routeId;
    private final String routeName;
    private final List<String> freightSummaries;
    private final List<RoutePlanStop> stops;

    public RoutePlan(long routeId,
                     String routeName,
                     List<String> freightSummaries,
                     List<RoutePlanStop> stops) {

        this.routeId = routeId;
        this.routeName = routeName;

        List<String> fs = new ArrayList<String>();
        if (freightSummaries != null) {
            int i;
            for (i = 0; i < freightSummaries.size(); i++) {
                fs.add(freightSummaries.get(i));
            }
        }
        this.freightSummaries = Collections.unmodifiableList(fs);

        List<RoutePlanStop> tmp = new ArrayList<RoutePlanStop>();
        if (stops != null) {
            int i;
            for (i = 0; i < stops.size(); i++) {
                tmp.add(stops.get(i));
            }
        }
        this.stops = Collections.unmodifiableList(tmp);
    }

    public long getRouteId() {
        return routeId;
    }

    public String getRouteName() {
        return routeName;
    }

    public List<String> getFreightSummaries() {
        return freightSummaries;
    }

    public List<RoutePlanStop> getStops() {
        return stops;
    }
}
