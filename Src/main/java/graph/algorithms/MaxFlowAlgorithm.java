package graph.algorithms;

import graph.Edge;
import graph.Graph;

import java.util.*;

/**
 * Edmonds–Karp algorithm
 * Temporal complexity: O(V * E^2)
 */
class MaxFlowAlgorithm {

    static <V> int compute(Graph<V, Integer> graph, V source, V sink) {

        Map<Edge<V, Integer>, Integer> residual = new HashMap<>();
        for (Edge<V, Integer> e : graph.edges()) {
            residual.put(e, e.getWeight());
            Edge<V, Integer> reverse = graph.edge(e.getVDest(), e.getVOrig());
            if (reverse != null && !residual.containsKey(reverse)) {
                residual.put(reverse, 0);
            }
        }

        int maxFlow = 0;
        Map<V, Edge<V, Integer>> parent;

        while ((parent = bfs(graph, source, sink, residual)) != null) {

            int pathFlow = Integer.MAX_VALUE;

            for (V v = sink; !v.equals(source); ) {
                Edge<V, Integer> e = parent.get(v);
                pathFlow = Math.min(pathFlow, residual.get(e));
                v = e.getVOrig();
            }

            for (V v = sink; !v.equals(source); ) {
                Edge<V, Integer> e = parent.get(v);
                residual.put(e, residual.get(e) - pathFlow);

                Edge<V, Integer> reverse = graph.edge(e.getVDest(), e.getVOrig());
                if (reverse == null) {
                    reverse = new Edge<>(e.getVDest(), e.getVOrig(), 0);
                    residual.put(reverse, 0);
                }
                residual.put(reverse, residual.get(reverse) + pathFlow);

                v = e.getVOrig();
            }

            maxFlow += pathFlow;
        }

        return maxFlow;
    }

    private static <V> Map<V, Edge<V, Integer>> bfs(
            Graph<V, Integer> graph,
            V source,
            V sink,
            Map<Edge<V, Integer>, Integer> residual) {

        Queue<V> queue = new LinkedList<>();
        Set<V> visited = new HashSet<>();
        Map<V, Edge<V, Integer>> parent = new HashMap<>();

        queue.add(source);
        visited.add(source);

        while (!queue.isEmpty()) {
            V u = queue.poll();

            for (Edge<V, Integer> e : graph.outgoingEdges(u)) {
                V v = e.getVDest();

                if (!visited.contains(v) && residual.getOrDefault(e, 0) > 0) {
                    parent.put(v, e);
                    visited.add(v);
                    queue.add(v);

                    if (v.equals(sink)) {
                        return parent;
                    }
                }
            }
        }
        return null;
    }
}
