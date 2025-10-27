package Src.warehouse.routing;

import java.util.List;

/** Result for a single trolley: ordered path and total distance. */
public  class PickPathResult {
    private final List<PickStop> orderedStops;
    private final int totalDistance;

    public PickPathResult(List<PickStop> orderedStops, int totalDistance) {
        this.orderedStops = List.copyOf(orderedStops);
        this.totalDistance = totalDistance;
    }

    public final List<PickStop> orderedStops() { return orderedStops; }
    public final int totalDistance() { return totalDistance; }
}
