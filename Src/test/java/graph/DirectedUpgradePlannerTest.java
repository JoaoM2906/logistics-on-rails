package graph;

import graph.algorithms.DirectedUpgradePlanner;
import graph.algorithms.UpgradePlanResult;
import graph.map.MapGraph;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * USEI11 - Directed Line Upgrade Plan
 * Tests the algorithm layer (DirectedUpgradePlanner + UpgradePlanResult).
 *
 * Covers:
 *  - Acyclic graph => returns full topological order
 *  - Simple 2-node cycle => returns cycle stations + cycle edges
 *  - Self-loop cycle => treated as a cycle
 *  - Directed requirement => throws if graph is not directed
 */
class DirectedUpgradePlannerTest {

    @Test
    void computePlan_whenGraphIsUndirected_throws() {
        MapGraph<String, Double> g = new MapGraph<>(false);
        g.addEdge("A", "B", 1.0);

        assertThrows(IllegalArgumentException.class, () -> DirectedUpgradePlanner.computePlan(g));
    }

    @Test
    void computePlan_whenAcyclic_returnsFullTopologicalOrder() {
        // A -> B -> C
        MapGraph<String, Double> g = new MapGraph<>(true);
        g.addEdge("A", "B", 1.0);
        g.addEdge("B", "C", 1.0);

        UpgradePlanResult<String, Double> res = DirectedUpgradePlanner.computePlan(g);

        assertFalse(res.hasCycles(), "Acyclic graph must not report cycles");
        assertEquals(Set.of(), res.getCycleStations(), "Cycle stations must be empty");
        assertEquals(List.of(), res.getCycleEdges(), "Cycle edges must be empty");

        List<String> order = res.getOrder();
        assertEquals(3, order.size(), "Order must include all vertices");

        // validate topological constraints: A before B before C
        assertTrue(order.indexOf("A") < order.indexOf("B"), "A must be before B");
        assertTrue(order.indexOf("B") < order.indexOf("C"), "B must be before C");
    }

    @Test
    void computePlan_whenTwoNodeCycle_returnsCycleStationsAndEdges() {
        // A <-> B
        MapGraph<String, Double> g = new MapGraph<>(true);
        g.addEdge("A", "B", 2.0);
        g.addEdge("B", "A", 3.0);

        UpgradePlanResult<String, Double> res = DirectedUpgradePlanner.computePlan(g);

        assertTrue(res.hasCycles(), "Cycle must be detected");
        assertTrue(res.getOrder().isEmpty(), "Order must be empty on cycle outcome");

        assertEquals(Set.of("A", "B"), res.getCycleStations(), "Cycle stations must include A and B");

        // validate the two directed edges exist (don't assume exact size)
        boolean hasAB = res.getCycleEdges().stream()
                .anyMatch(e -> e.getVOrig().equals("A") && e.getVDest().equals("B"));
        boolean hasBA = res.getCycleEdges().stream()
                .anyMatch(e -> e.getVOrig().equals("B") && e.getVDest().equals("A"));

        assertTrue(hasAB, "Must contain edge A->B");
        assertTrue(hasBA, "Must contain edge B->A");
        assertTrue(res.getCycleEdges().size() >= 2, "Cycle edges must include at least the SCC internal edges");
    }

    @Test
    void computePlan_whenSelfLoop_exists_reportsCycle() {
        // A -> A (self-loop) means cycle
        MapGraph<String, Double> g = new MapGraph<>(true);
        g.addEdge("A", "A", 1.0);

        UpgradePlanResult<String, Double> res = DirectedUpgradePlanner.computePlan(g);

        assertTrue(res.hasCycles(), "Self-loop must be treated as a cycle");
        assertTrue(res.getOrder().isEmpty(), "Order must be empty on cycle outcome");

        assertEquals(Set.of("A"), res.getCycleStations(), "Cycle stations must include A");

        // IMPORTANT: MapGraph may store self-loops in a way that results in >1 edge.
        // So we assert presence instead of exact size.
        boolean hasSelfLoop = res.getCycleEdges().stream()
                .anyMatch(e -> e.getVOrig().equals("A") && e.getVDest().equals("A"));

        assertTrue(hasSelfLoop, "Cycle edges must include the self-loop A->A");
        assertTrue(res.getCycleEdges().size() >= 1, "Must have at least one edge in the cycle");
    }
}
