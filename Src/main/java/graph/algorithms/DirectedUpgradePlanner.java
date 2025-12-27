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
            // Acyclic: valid full ordering
            return new UpgradePlanResult<>(topo, Collections.emptySet(), Collections.emptyList());
        }

        // 2) Cyclic: compute SCCs, extract cycle nodes/edges
        List<Set<V>> sccs = tarjanSCC(g);

        Set<V> cycleStations = new LinkedHashSet<>();
        for (Set<V> scc : sccs) {
            if (scc.size() > 1) {
                cycleStations.addAll(scc);
            } else {
                // size == 1: only a cycle if there is a self-loop
                V v = scc.iterator().next();
                if (g.edge(v, v) != null) cycleStations.add(v);
            }
        }

        List<Edge<V,E>> cycleEdges = new ArrayList<>();
        if (!cycleStations.isEmpty()) {
            for (Edge<V,E> e : g.edges()) {
                if (cycleStations.contains(e.getVOrig()) && cycleStations.contains(e.getVDest())) {
                    cycleEdges.add(e);
                }
            }
        }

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

        return order; // if size < V => cycle exists
    }

    // -------------------------
    // Tarjan SCC (cycle detection)
    // -------------------------
    private static <V,E> List<Set<V>> tarjanSCC(Graph<V,E> g) {
        Map<V,Integer> index = new HashMap<>();
        Map<V,Integer> lowlink = new HashMap<>();
        Deque<V> stack = new ArrayDeque<>();
        Set<V> onStack = new HashSet<>();
        List<Set<V>> result = new ArrayList<>();

        int[] idx = {0};

        for (V v : g.vertices()) {
            if (!index.containsKey(v)) {
                strongConnect(v, g, idx, index, lowlink, stack, onStack, result);
            }
        }
        return result;
    }

    private static <V,E> void strongConnect(
            V v,
            Graph<V,E> g,
            int[] idx,
            Map<V,Integer> index,
            Map<V,Integer> lowlink,
            Deque<V> stack,
            Set<V> onStack,
            List<Set<V>> result
    ) {
        index.put(v, idx[0]);
        lowlink.put(v, idx[0]);
        idx[0]++;

        stack.push(v);
        onStack.add(v);

        for (Edge<V,E> e : g.outgoingEdges(v)) {
            V w = e.getVDest();
            if (!index.containsKey(w)) {
                strongConnect(w, g, idx, index, lowlink, stack, onStack, result);
                lowlink.put(v, Math.min(lowlink.get(v), lowlink.get(w)));
            } else if (onStack.contains(w)) {
                lowlink.put(v, Math.min(lowlink.get(v), index.get(w)));
            }
        }

        if (Objects.equals(lowlink.get(v), index.get(v))) {
            Set<V> scc = new LinkedHashSet<>();
            V w;
            do {
                w = stack.pop();
                onStack.remove(w);
                scc.add(w);
            } while (!w.equals(v));
            result.add(scc);
        }
    }
}
