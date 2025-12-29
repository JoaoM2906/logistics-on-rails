package graph;

import graph.algorithms.MaxFlowResult;
import graph.algorithms.MaxFlowService;
import graph.map.MapGraph;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class USEI14MaxFlowTest {

    @Test
    public void testMultiplePathsMaxFlow() {

        // Graph with multiple possible paths between source and target.
        // The algorithm must choose the combination of paths that maximizes total flow.

        MapGraph<String, Integer> graph = new MapGraph<>(true);

        graph.addEdge("A", "B", 10);
        graph.addEdge("A", "C", 5);
        graph.addEdge("B", "C", 15);
        graph.addEdge("B", "D", 10);
        graph.addEdge("C", "D", 10);

        MaxFlowResult result =
                MaxFlowService.execute(graph, "A", "D");

        assertEquals("A", result.getSourceStid());
        assertEquals("D", result.getTargetStid());
        assertEquals(15, result.getMaxFlowValue());
    }

    @Test
    public void testSinglePathMaxFlow() {

        // Graph with a single path from source to target.
        // The maximum flow is limited by the smallest edge capacity on that path.

        MapGraph<String, Integer> graph = new MapGraph<>(true);

        graph.addEdge("A", "B", 7);
        graph.addEdge("B", "C", 7);

        MaxFlowResult result =
                MaxFlowService.execute(graph, "A", "C");

        assertEquals(7, result.getMaxFlowValue());
    }

    @Test
    public void testNoPathMaxFlow() {

        // Source and target exist in the graph but are not connected.
        // Since no path exists, the expected maximum flow is zero.

        MapGraph<String, Integer> graph = new MapGraph<>(true);

        graph.addEdge("A", "B", 10);
        graph.addEdge("C", "D", 10);

        MaxFlowResult result =
                MaxFlowService.execute(graph, "A", "D");

        assertEquals(0, result.getMaxFlowValue());
    }

    @Test
    public void testSourceEqualsTarget() {

        // Source and target are the same station.
        // By definition, no flow needs to be sent, so the maximum flow is zero.

        MapGraph<String, Integer> graph = new MapGraph<>(true);

        graph.addEdge("A", "B", 10);

        MaxFlowResult result =
                MaxFlowService.execute(graph, "A", "A");

        assertEquals(0, result.getMaxFlowValue());
    }
}
