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
 * Loads the rail network from CSV, builds a directed graph with capacities,
 * asks the user for source and target stations, and computes the maximum flow.
 */
public class MaxFlowUS14Main {

    private static final String DEFAULT_CSV_PATH =
            "Src/main/java/warehouse/data/stationData/station_to_station.csv";

    public static void main(String[] args) throws IOException {

        Path csvPath = resolveCsvPath(args);

        MapGraph<String, Integer> graph = new MapGraph<>(true);

        Map<String, String> idToKey = loadCsvIntoGraph(csvPath, graph);

        System.out.println("=== USEI14 – Maximum Throughput Between Two Hubs ===");
        System.out.println("Input CSV: " + csvPath.toAbsolutePath());
        System.out.println("Stations loaded : " + graph.numVertices());
        System.out.println("Connections     : " + graph.numEdges());
        System.out.println();

        System.out.println("Stations loaded:");
        for (String station : graph.vertices()) {
            System.out.println(station);
        }

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter source station ID: ");
        String sourceId = scanner.nextLine().trim();
        String source = idToKey.get(sourceId);

        System.out.print("Enter target station ID: ");
        String targetId = scanner.nextLine().trim();
        String target = idToKey.get(targetId);

        // Validation
        if (source == null) {
            System.out.println("Error: source station not found in the graph.");
            return;
        }

        if (target == null) {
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

        // Output
        System.out.println();
        System.out.println("=== RESULT ===");
        System.out.println("Source station : " + result.getSourceStid());
        System.out.println("Target station : " + result.getTargetStid());
        System.out.println("Maximum flow   : " + result.getMaxFlowValue());

    }

    // ---------------------------------------------------------------------
    // CSV loading (returns map id -> key)
    // ---------------------------------------------------------------------
    private static Map<String, String> loadCsvIntoGraph(Path csvPath, MapGraph<String, Integer> g)
            throws IOException {

        List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("CSV file is empty: " + csvPath);
        }

        // Header
        List<String> header = parseSemicolonCsvLine(lines.get(0));
        Map<String, Integer> col = new HashMap<>();
        for (int i = 0; i < header.size(); i++) {
            col.put(header.get(i).trim(), i);
        }

        int idxFromId   = col.get("Station van vertrek (id)");
        int idxFromName = col.get("Station van vertrek");
        int idxToId     = col.get("Aankomstation (id)");
        int idxToName   = col.get("Aankomststation");
        int idxLen      = col.get("Lengte");

        Map<String, String> idToKey = new HashMap<>();

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null || line.isBlank()) continue;

            List<String> fields = parseSemicolonCsvLine(line);
            if (fields.size() <= idxLen) continue;

            String fromKey = fields.get(idxFromId).trim() + "-" + fields.get(idxFromName).trim();
            String toKey   = fields.get(idxToId).trim() + "-" + fields.get(idxToName).trim();

            int capacity = parseIntSafe(fields.get(idxLen));
            if (capacity <= 0) {
                System.out.println("Ignoring edge with 0 capacity: " + fromKey + " -> " + toKey);
                continue;
            }

            g.addEdge(fromKey, toKey, capacity);


            idToKey.put(fields.get(idxFromId).trim(), fromKey);
            idToKey.put(fields.get(idxToId).trim(), toKey);
        }

        return idToKey;
    }

    private static Path resolveCsvPath(String[] args) {
        if (args != null && args.length > 0 && !args[0].isBlank()) {
            return Paths.get(args[0]);
        }
        return Paths.get(DEFAULT_CSV_PATH);
    }

    private static List<String> parseSemicolonCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ';' && !inQuotes) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        return out;
    }

    private static int parseIntSafe(String s) {
        if (s == null || s.isBlank()) return 0;
        try {
            return (int) Double.parseDouble(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
