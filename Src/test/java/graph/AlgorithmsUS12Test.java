package graph;

import org.junit.jupiter.api.Test;
import warehouse.Domain.Station;
import warehouse.Infrastructure.GraphLoader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test for User Story 12: Minimal Backbone Network.
 * This test validates Kruskal's algorithm implementation using real data
 * and generates a visual representation of the network.
 */
class AlgorithmsUS12Test {

    // Paths to the CSV files (Ensure these paths are correct for your environment)
    final String STATIONS_FILE = "/Users/macbook/IdeaProjects/sem3-pi-25-26-g033-repo/Src/main/java/warehouse/data/stationData/stations.csv";
    final String LINES_FILE = "/Users/macbook/IdeaProjects/sem3-pi-25-26-g033-repo/Src/main/java/warehouse/data/stationData/lines.csv";

    @Test
    void testRealWorldKruskal() {
        System.out.println("=== US12 TEST START: Minimal Backbone Network ===");

        // 1. ARRANGE: Load the network graph from CSV files
        Graph<Station, Double> network = GraphLoader.loadGraph(STATIONS_FILE, LINES_FILE);

        assertNotNull(network, "The network graph should not be null.");
        assertTrue(network.numVertices() > 0, "The graph should contain vertices.");

        System.out.println("-> Network Loaded: " + network.numVertices() + " Stations.");

        // 2. ACT: Execute Kruskal's Algorithm to find the Minimum Spanning Tree (MST)
        long startTime = System.currentTimeMillis();
        Graph<Station, Double> backbone = Algorithms.kruskal(network, Double::compare);
        long endTime = System.currentTimeMillis();

        System.out.println("-> Algorithm Execution Time: " + (endTime - startTime) + "ms");

        // 3. ASSERT: Validate the MST structure
        // Rule 1: The backbone must connect all reachable stations (Spanning Tree)
        assertEquals(network.numVertices(), backbone.numVertices(),
                "The backbone must connect all original stations.");

        // Rule 2: Calculate expected edges based on graph type
        // In a Minimum Spanning Tree, Edges = Vertices - 1
        int expectedEdges = network.numVertices() - 1;

        // If the graph is Undirected, the internal MatrixGraph implementation counts
        // edges twice (A->B and B->A), so we expect double the number of edges.
        if (!backbone.isDirected()) {
            expectedEdges *= 2;
        }

        assertEquals(expectedEdges, backbone.numEdges(),
                "Number of edges is incorrect. (Note: Undirected graphs double-count edges internally).");

        System.out.println("-> Mathematical Validation: SUCCESS.");
        System.out.println("-> Vertices: " + backbone.numVertices());
        System.out.println("-> Edges (Internal Count): " + backbone.numEdges());
        System.out.println("-> Real Connections: " + (backbone.numEdges() / 2));

        // 4. VISUALIZATION: Generate the DOT file for visual inspection
        generateDotFile(backbone, "us12_output.dot");
    }

    /**
     * Generates a Graphviz DOT file representing the graph.
     * Handles coordinate normalization to ensure the map renders correctly in SVG format.
     */
    private void generateDotFile(Graph<Station, Double> g, String filename) {
        if (g == null || g.numVertices() == 0) return;

        // 1. Find the geographical bounds (Min/Max coordinates)
        double minX = Double.MAX_VALUE, maxX = Double.MIN_VALUE;
        double minY = Double.MAX_VALUE, maxY = Double.MIN_VALUE;

        for (Station s : g.vertices()) {
            if (s.getCoordX() < minX) minX = s.getCoordX();
            if (s.getCoordX() > maxX) maxX = s.getCoordX();
            if (s.getCoordY() < minY) minY = s.getCoordY();
            if (s.getCoordY() > maxY) maxY = s.getCoordY();
        }

        // 2. Calculate Scale Factor
        // Graphviz 'neato' engine interprets coordinates as inches (72 DPI).
        // Using raw coordinates results in a massive image (~144,000 pixels wide) which appears white/blank.
        // We scale the map width to ~25 units, resulting in a visible image width of approx 1800 pixels.
        double width = maxX - minX;
        double scaleFactor = (width > 0) ? 25.0 / width : 1.0;

        StringBuilder sb = new StringBuilder();
        sb.append("graph backbone {\n");
        sb.append("  graph [bgcolor=white, ratio=equal];\n"); // ratio=equal preserves geographical aspect ratio

        // Node styling: small circles for stations
        sb.append("  node [shape=circle, fixedsize=true, width=0.05, label=\"\", style=filled, fillcolor=black];\n");
        sb.append("  edge [color=red, penwidth=2.0];\n");

        for (Station s : g.vertices()) {
            // 3. Normalize Coordinates
            // Shift X to start at 0 and scale down
            double normX = (s.getCoordX() - minX) * scaleFactor;
            // Shift Y, scale down, and INVERT it (Map Y goes up, Screen Y goes down)
            // Note: In this specific dataset, simple scaling (maxY - coord) aligns the visual correctly.
            double normY = (maxY - s.getCoordY()) * scaleFactor;

            // Use Locale.US to ensure coordinates use dots (10.5) instead of commas (10,5)
            sb.append(String.format(Locale.US, "  \"%d\" [pos=\"%.3f,%.3f!\"];\n",
                    s.getId(), normX, normY));
        }

        for (Edge<Station, Double> e : g.edges()) {
            // Avoid drawing duplicate lines for undirected edges (A--B and B--A)
            if (e.getVOrig().getId() < e.getVDest().getId()) {
                sb.append(String.format("  \"%d\" -- \"%d\";\n",
                        e.getVOrig().getId(), e.getVDest().getId()));
            }
        }
        sb.append("}\n");

        try (FileWriter fw = new FileWriter(filename)) {
            fw.write(sb.toString());
            System.out.println("-> DOT File Generated (Scaled for visibility): " + filename);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}