package graph;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class BellmanFordResult<V> {
    public final boolean ok;
    public final boolean reachable;
    public final boolean negativeCycle;

    public final LinkedList<V> path;      // if ok && reachable && !negativeCycle
    public final Double totalCost;        // if ok && reachable && !negativeCycle

    public final List<V> cycleVertices;   // if negativeCycle
    public final List<Edge<V, Double>> cycleEdges; // if negativeCycle

    private BellmanFordResult(boolean ok,
                              boolean reachable,
                              boolean negativeCycle,
                              LinkedList<V> path,
                              Double totalCost,
                              List<V> cycleVertices,
                              List<Edge<V, Double>> cycleEdges) {

        this.ok = ok;
        this.reachable = reachable;
        this.negativeCycle = negativeCycle;
        this.path = path;
        this.totalCost = totalCost;
        this.cycleVertices = cycleVertices;
        this.cycleEdges = cycleEdges;
    }

    public static <V> BellmanFordResult<V> ok(LinkedList<V> path, Double totalCost) {
        return new BellmanFordResult<>(
                true, true, false,
                path, totalCost,
                Collections.emptyList(), Collections.emptyList()
        );
    }

    public static <V> BellmanFordResult<V> unreachable() {
        return new BellmanFordResult<>(
                true, false, false,
                new LinkedList<>(), null,
                Collections.emptyList(), Collections.emptyList()
        );
    }

    public static <V> BellmanFordResult<V> negativeCycle(List<V> cycleVertices, List<Edge<V, Double>> cycleEdges) {
        return new BellmanFordResult<>(
                true, false, true,
                new LinkedList<>(), null,
                cycleVertices, cycleEdges
        );
    }

    public static <V> BellmanFordResult<V> invalid() {
        return new BellmanFordResult<>(
                false, false, false,
                new LinkedList<>(), null,
                Collections.emptyList(), Collections.emptyList()
        );
    }
}
