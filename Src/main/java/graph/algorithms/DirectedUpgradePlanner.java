package graph.algorithms;

import graph.Edge;
import graph.Graph;

import java.util.*;

public final class DirectedUpgradePlanner {

    private DirectedUpgradePlanner() {}

    public static <V,E> UpgradePlanResult<V,E> computePlan(Graph<V,E> g) {
        if (!g.isDirected()) {
            throw new IllegalArgumentException("Upgrade plan requires a DIRECTED graph.");
        }

        // 1) Try topological order (Kahn)
        List<V> topo = topoSortKahn(g);
        if (topo.size() == g.numVertices()) {
            return new UpgradePlanResult<>(topo, Collections.emptySet(), Collections.emptyList());
        }

        // 2) Cyclic: extract ONE concrete cycle (not SCC union)
        List<V> cycleVertices = findAnyDirectedCycleVertices(g);

        // Fallback (shouldn't happen if topo failed)
        if (cycleVertices.isEmpty()) {
            return new UpgradePlanResult<>(Collections.emptyList(), Collections.emptySet(), Collections.emptyList());
        }

        // Build cycle edges following the vertex sequence
        List<Edge<V,E>> cycleEdges = new ArrayList<>();
        for (int i = 0; i < cycleVertices.size() - 1; i++) {
            V a = cycleVertices.get(i);
            V b = cycleVertices.get(i + 1);
            Edge<V,E> e = g.edge(a, b);
            if (e != null) cycleEdges.add(e);
        }

        Set<V> cycleStations = new LinkedHashSet<>(cycleVertices);

        return new UpgradePlanResult<>(Collections.emptyList(), cycleStations, cycleEdges);
    }

    // -------------------------
    // Kahn Topological Sort
    // -------------------------
    private static <V,E> List<V> topoSortKahn(Graph<V,E> g) {
        Map<V,Integer> indeg = new LinkedHashMap<>();
        for (V v : g.vertices()) indeg.put(v, 0);

        for (Edge<V,E> e : g.edges()) {
            indeg.put(e.getVDest(), indeg.get(e.getVDest()) + 1);
        }

        ArrayDeque<V> q = new ArrayDeque<>();
        for (Map.Entry<V,Integer> entry : indeg.entrySet()) {
            if (entry.getValue() == 0) q.add(entry.getKey());
        }

        List<V> order = new ArrayList<>(g.numVertices());
        while (!q.isEmpty()) {
            V v = q.remove();
            order.add(v);

            for (Edge<V,E> out : g.outgoingEdges(v)) {
                V w = out.getVDest();
                int newDeg = indeg.get(w) - 1;
                indeg.put(w, newDeg);
                if (newDeg == 0) q.add(w);
            }
        }
        return order;
    }

    // -------------------------
    // Find one directed cycle (DFS + recursion stack)
    // returns a list of vertices [v0, v1, ..., vk, v0]
    // -------------------------
    private static <V,E> List<V> findAnyDirectedCycleVertices(Graph<V,E> g) {
        Map<V, Integer> state = new HashMap<>(); // 0=unvisited, 1=visiting, 2=done
        Map<V, V> parent = new HashMap<>();

        for (V start : g.vertices()) {
            if (state.getOrDefault(start, 0) == 0) {
                List<V> cycle = dfsFindCycle(start, g, state, parent);
                if (!cycle.isEmpty()) return cycle;
            }
        }
        return Collections.emptyList();
    }

    private static <V,E> List<V> dfsFindCycle(
            V v,
            Graph<V,E> g,
            Map<V,Integer> state,
            Map<V,V> parent
    ) {
        state.put(v, 1); // visiting

        for (Edge<V,E> e : g.outgoingEdges(v)) {
            V w = e.getVDest();
            int st = state.getOrDefault(w, 0);

            if (st == 0) {
                parent.put(w, v);
                List<V> cycle = dfsFindCycle(w, g, state, parent);
                if (!cycle.isEmpty()) return cycle;
            } else if (st == 1) {
                // Found back-edge v -> w => cycle
                // Reconstruct path from v back to w using parent
                LinkedList<V> path = new LinkedList<>();
                path.addFirst(w);

                V cur = v;
                path.addFirst(cur);
                while (!cur.equals(w)) {
                    cur = parent.get(cur);
                    if (cur == null) break; // safety
                    path.addFirst(cur);
                }

                // close the cycle by adding w at end
                path.addLast(w);
                return path;
            }
        }

        state.put(v, 2); // done
        return Collections.emptyList();
    }
}
