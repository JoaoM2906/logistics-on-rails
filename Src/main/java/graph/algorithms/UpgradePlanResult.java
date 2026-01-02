package graph.algorithms;

import graph.Edge;
import java.util.*;

public class UpgradePlanResult<V,E> {
    private final List<V> order;                 // non-null if acyclic
    private final Set<V> cycleStations;          // non-empty if cyclic (ONE representative cycle-group)
    private final List<Edge<V,E>> cycleEdges;    // edges entirely inside that cycle SCC

    public UpgradePlanResult(List<V> order, Set<V> cycleStations, List<Edge<V,E>> cycleEdges) {
        this.order = order == null ? List.of() : List.copyOf(order);
        this.cycleStations = cycleStations == null ? Set.of() : Set.copyOf(cycleStations);
        this.cycleEdges = cycleEdges == null ? List.of() : List.copyOf(cycleEdges);
    }

    public boolean hasCycles() { return !cycleStations.isEmpty(); }
    public List<V> getOrder() { return order; }
    public Set<V> getCycleStations() { return cycleStations; }
    public List<Edge<V,E>> getCycleEdges() { return cycleEdges; }
}
