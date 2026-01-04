package graph;

import graph.matrix.MatrixGraph;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Comparator;

/**
 * Strict Unit Tests for Kruskal's Algorithm (US12).
 * Covers success scenarios, topology variations, boundary cases, and robustness.
 */
class AlgorithmsKruskalStrictTest {

    // Simple comparator for Doubles (used for edge weights/distances)
    private final Comparator<Double> doubleComparator = Double::compare;

    // ========================================================================================
    // 1. SUCCESS SCENARIOS (Happy Path)
    // ========================================================================================

    @Test
    void testKruskal_SimpleConnectedGraph_NoCycles() {
        System.out.println("Test 1: Simple Connected Graph (Triangle)");
        // Graph: A-B(10), B-C(10), A-C(20). Cycle A-B-C.
        // Expected MST: A-B(10) and B-C(10). Edge A-C(20) is ignored because it's the heaviest in the cycle.

        Graph<String, Double> graph = new MatrixGraph<>(false);
        graph.addVertex("A"); graph.addVertex("B"); graph.addVertex("C");

        graph.addEdge("A", "B", 10.0);
        graph.addEdge("B", "C", 10.0);
        graph.addEdge("A", "C", 20.0); // Heaviest edge, closes the cycle

        Graph<String, Double> mst = Algorithms.kruskal(graph, doubleComparator);

        assertNotNull(mst);
        assertEquals(3, mst.numVertices());

        // In an undirected graph, the matrix stores edges bi-directionally (A->B and B->A).
        // Vertices=3 -> Logical MST Edges = 2. Edges in Matrix = 4.
        assertEquals(4, mst.numEdges(), "Should have 2 logical edges (4 in the matrix)");

        double totalWeight = sumWeights(mst);
        // Sum (both directions): 10+10+10+10 = 40
        assertEquals(40.0, totalWeight, 0.01, "Total weight sum (bidirectional) should be 40");
    }

    @Test
    void testKruskal_EqualWeights() {
        System.out.println("Test 2: Edges with equal weights");
        // The algorithm must not fail (loop or duplicate) if it has to choose between equal edges.
        // A-B(5), B-C(5), A-C(5).

        Graph<String, Double> graph = new MatrixGraph<>(false);
        graph.addVertex("A"); graph.addVertex("B"); graph.addVertex("C");

        graph.addEdge("A", "B", 5.0);
        graph.addEdge("B", "C", 5.0);
        graph.addEdge("A", "C", 5.0);

        Graph<String, Double> mst = Algorithms.kruskal(graph, doubleComparator);

        assertEquals(3, mst.numVertices());
        // It must choose any 2 edges. Logical sum = 10. Matrix sum = 20.
        assertEquals(20.0, sumWeights(mst), 0.01);
    }

    // ========================================================================================
    // 2. TOPOLOGY SCENARIOS (Different Structures)
    // ========================================================================================

    @Test
    void testKruskal_DisconnectedGraph_Forest() {
        System.out.println("Test 3: Disconnected Graph (Forest)");
        // Cluster 1: A-B(10)
        // Cluster 2: C-D(10)
        // There is no connection between B and C.
        // Kruskal must return a "Forest" (2 separate trees), not crash or force a connection.

        Graph<String, Double> graph = new MatrixGraph<>(false);
        graph.addVertex("A"); graph.addVertex("B");
        graph.addVertex("C"); graph.addVertex("D");

        graph.addEdge("A", "B", 10.0);
        graph.addEdge("C", "D", 10.0);

        Graph<String, Double> mst = Algorithms.kruskal(graph, doubleComparator);

        assertEquals(4, mst.numVertices(), "All vertices must be present in the result");
        assertEquals(4, mst.numEdges(), "Must keep the 2 logical edges (4 physical edges)");
        // Ensure no "ghost edge" was created between clusters
    }

    @Test
    void testKruskal_LinearGraph() {
        System.out.println("Test 4: Linear Graph (A-B-C-D)");
        // The MST of a line is the line itself. No edges should be removed.

        Graph<String, Double> graph = new MatrixGraph<>(false);
        graph.addVertex("A"); graph.addVertex("B"); graph.addVertex("C");

        graph.addEdge("A", "B", 1.0);
        graph.addEdge("B", "C", 1.0);

        Graph<String, Double> mst = Algorithms.kruskal(graph, doubleComparator);

        assertEquals(3, mst.numVertices());
        assertEquals(4, mst.numEdges()); // 2 logical edges * 2
    }

    // ========================================================================================
    // 3. BOUNDARY CASES (Edge Cases)
    // ========================================================================================

    @Test
    void testKruskal_EmptyGraph() {
        System.out.println("Test 5: Empty Graph");
        Graph<String, Double> graph = new MatrixGraph<>(false);

        Graph<String, Double> mst = Algorithms.kruskal(graph, doubleComparator);

        assertNotNull(mst);
        assertEquals(0, mst.numVertices());
        assertEquals(0, mst.numEdges());
    }

    @Test
    void testKruskal_SingleVertex() {
        System.out.println("Test 6: Single Vertex Graph");
        Graph<String, Double> graph = new MatrixGraph<>(false);
        graph.addVertex("Solo");

        Graph<String, Double> mst = Algorithms.kruskal(graph, doubleComparator);

        assertNotNull(mst);
        assertEquals(1, mst.numVertices());
        assertEquals(0, mst.numEdges());
    }

    @Test
    void testKruskal_TwoVertices_OneEdge() {
        System.out.println("Test 7: Graph with 2 Vertices and 1 Edge");
        Graph<String, Double> graph = new MatrixGraph<>(false);
        graph.addVertex("A"); graph.addVertex("B");
        graph.addEdge("A", "B", 100.0);

        Graph<String, Double> mst = Algorithms.kruskal(graph, doubleComparator);

        assertEquals(2, mst.numVertices());
        assertEquals(2, mst.numEdges()); // 1 logical edge (2 physical)
    }

    // ========================================================================================
    // 4. ROBUSTNESS (Invalid Inputs)
    // ========================================================================================

    @Test
    void testKruskal_NullInput() {
        System.out.println("Test 8: Null Input");
        // Expected behavior depends on implementation.
        // Usually returns null or throws exception. Adjust assertion based on your code.

        Graph<String, Double> mst = Algorithms.kruskal(null, doubleComparator);
        assertNull(mst, "If graph is null, it should return null");
    }

    // ========================================================================================
    // UTILS
    // ========================================================================================

    /**
     * Helper method to sum edge weights.
     * WARNING: In an undirected MatrixGraph, edges appear twice (A->B and B->A).
     * This method sums EVERYTHING. If you want the real MST weight, divide the result by 2.
     */
    private double sumWeights(Graph<String, Double> g) {
        double sum = 0;
        for (graph.Edge<String, Double> e : g.edges()) {
            sum += e.getWeight();
        }
        return sum;
    }
}