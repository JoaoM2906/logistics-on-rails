package warehouse.routing;

import java.util.Collections;
import java.util.List;

/** Result for a single trolley: ordered path and total distance. */
public  class PickPathResult {
    private final List<PickStop> orderedStops;
    private final int totalDistance;

    public PickPathResult(List<PickStop> orderedStops, int totalDistance) {
        this.orderedStops = List.copyOf(orderedStops);
        this.totalDistance = totalDistance;
    }

    public List<PickStop> orderedStops() { return Collections.unmodifiableList(orderedStops); }
    public int totalDistance() { return totalDistance; }
}
