package warehouse;

import graph.algorithms.MaxFlowResult;
import graph.algorithms.MaxFlowService;
import graph.map.MapGraph;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * USEI14 — Maximum Throughput Between Two Hubs (Console Runner)
 *
 * Reads the rail network from CSV, builds a directed graph with capacities,
 * asks the user for source and target stations, and computes the maximum flow.
 */
public class MaxFlowUS14Main {

    private static final String DEFAULT_CSV_PATH =
            "Src/main/java/warehouse/data/stationData/station_to_station.csv";

    public static void main(String[] args) throws IOException {

        Path csvPath = resolveCsvPath(args);

        MapGraph<String, Integer> graph = new MapGraph<>(true);

        loadCsvIntoGraph(csvPath, graph);

        Scanner scanner = new Scanner(System.in);

        System.out.println("=== USEI14 – Maximum Throughput Between Two Hubs ===");
        System.out.println("Input CSV: " + csvPath.toAbsolutePath());
        System.out.println();

        // Show available stations

        // Read user input
        System.out.print("Enter source station ID: ");
        String source = scanner.nextLine().trim();

        System.out.print("Enter target station ID: ");
        String target = scanner.nextLine().trim();

        // Validate input
        if (!graph.vertices().contains(source)) {
            System.out.println("Error: source station not found in the graph.");
            return;
        }

        if (!graph.vertices().contains(target)) {
            System.out.println("Error: target station not found in the graph.");
            return;
        }

        if (source.equals(target)) {
            System.out.println("Error: source and target must be different.");
            return;
        }

        // Execute USEI14
        MaxFlowResult result =
                MaxFlowService.execute(graph, source, target);

        // Expected returns
        System.out.println();
        System.out.println("=== RESULT ===");
        System.out.println("Source station: " + result.getSourceStid());
        System.out.println("Target station: " + result.getTargetStid());
        System.out.println("Maximum flow value: " + result.getMaxFlowValue());
        System.out.println("Temporal complexity: O(V * E²)");
    }

    // ---------------------------------------------------------------------
    // CSV loading (same logic style as US11)
    // ---------------------------------------------------------------------

    private static Path resolveCsvPath(String[] args) {
        if (args != null && args.length > 0 && !args[0].isBlank()) {
            return Paths.get(args[0]);
        }
        return Paths.get(DEFAULT_CSV_PATH);
    }

    private static void loadCsvIntoGraph(Path csvPath, MapGraph<String, Integer> g)
            throws IOException {

        List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("CSV file is empty: " + csvPath);
        }

        // Skip header
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null || line.isBlank()) continue;

            String[] fields = line.split(";");

            // Adjust indices if CSV changes
            String fromId   = fields[0].trim();
            String fromName = fields[1].trim();
            String toId     = fields[2].trim();
            String toName   = fields[3].trim();
            int capacity    = parseIntSafe(fields[4]);

            String fromKey = fromId + "-" + fromName;
            String toKey   = toId + "-" + toName;

            g.addEdge(fromKey, toKey, capacity);
        }
    }

    private static int parseIntSafe(String s) {
        if (s == null || s.isBlank()) return 0;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
