package transport.app.routeplanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RoutePlan {
    private final int routeId;
    private final String routeName;
    private final List<RoutePlanStop> stops;

    public RoutePlan(int routeId, String routeName, List<RoutePlanStop> stops) {
        this.routeId = routeId;
        this.routeName = routeName;
        this.stops = (stops == null) ? new ArrayList<>() : new ArrayList<>(stops);
    }

    public int getRouteId() {
        return routeId;
    }

    public String getRouteName() {
        return routeName;
    }

    public List<RoutePlanStop> getStops() {
        return Collections.unmodifiableList(stops);
    }
}
