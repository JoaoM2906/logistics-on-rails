package graph;

import graph.algorithms.MaxFlowResult;
import graph.algorithms.MaxFlowService;
import graph.map.MapGraph;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class USEI14MaxFlowTest {

    @Test
    public void testMultiplePathsMaxFlow() {
        // Multiple paths A->B->D and A->C->D
        MapGraph<String, Integer> graph = new MapGraph<>(true);

        graph.addEdge("A", "B", 10);
        graph.addEdge("A", "C", 5);
        graph.addEdge("B", "C", 15);
        graph.addEdge("B", "D", 10);
        graph.addEdge("C", "D", 10);

        MaxFlowResult result = MaxFlowService.execute(graph, "A", "D");

        assertEquals("A", result.getSourceStid());
        assertEquals("D", result.getTargetStid());
        assertEquals(15, result.getMaxFlowValue()); // Correct max flow
    }

    @Test
    public void testSinglePathMaxFlow() {
        // Only one path from A->B->C
        MapGraph<String, Integer> graph = new MapGraph<>(true);

        graph.addEdge("A", "B", 7);
        graph.addEdge("B", "C", 7);

        MaxFlowResult result = MaxFlowService.execute(graph, "A", "C");

        assertEquals("A", result.getSourceStid());
        assertEquals("C", result.getTargetStid());
        assertEquals(7, result.getMaxFlowValue());
    }

    @Test
    public void testNoPathMaxFlow() {
        // Nodes exist but are disconnected
        MapGraph<String, Integer> graph = new MapGraph<>(true);

        graph.addEdge("A", "B", 10);
        graph.addEdge("C", "D", 10);

        MaxFlowResult result = MaxFlowService.execute(graph, "A", "D");

        assertEquals("A", result.getSourceStid());
        assertEquals("D", result.getTargetStid());
        assertEquals(0, result.getMaxFlowValue());
    }

    @Test
    public void testSourceEqualsTarget() {
        // Source and target are the same
        MapGraph<String, Integer> graph = new MapGraph<>(true);

        graph.addEdge("A", "B", 10);

        MaxFlowResult result = MaxFlowService.execute(graph, "A", "A");

        assertEquals("A", result.getSourceStid());
        assertEquals("A", result.getTargetStid());
        assertEquals(0, result.getMaxFlowValue());
    }

    @Test
    public void testParallelPathsWithDifferentCapacities() {
        // Two parallel paths from A->D
        // A->B->D capacity 4, A->C->D capacity 6
        // Maximum flow should be 10 (sum of two paths)
        MapGraph<String, Integer> graph = new MapGraph<>(true);

        graph.addEdge("A", "B", 4);
        graph.addEdge("B", "D", 4);
        graph.addEdge("A", "C", 6);
        graph.addEdge("C", "D", 6);

        MaxFlowResult result = MaxFlowService.execute(graph, "A", "D");

        assertEquals("A", result.getSourceStid());
        assertEquals("D", result.getTargetStid());
        assertEquals(10, result.getMaxFlowValue());
    }
}
