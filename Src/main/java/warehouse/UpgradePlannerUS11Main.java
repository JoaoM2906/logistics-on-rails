package warehouse;

import graph.Edge;
import graph.algorithms.DirectedUpgradePlanner;
import graph.algorithms.UpgradePlanResult;
import graph.map.MapGraph;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * US11 - Directed Line Upgrade Plan (Console Runner)
 *
 * Reads a semicolon-separated CSV (with quoted fields) and builds a directed graph:
 *   "Station van vertrek" -> "Aankomststation"
 *
 * Output:
 *  - If the graph is acyclic: prints a complete topological upgrade order.
 *  - If the graph has cycles: prints a partial order, cycle stations, and cycle edges.
 */
public class UpgradePlannerUS11Main {

    // Change this default to a relative project path if you prefer
    private static final String DEFAULT_CSV_PATH =
            "C:\\Users\\MSI\\Desktop\\sem3-pi-25-26-g033-repo\\Src\\main\\java\\warehouse\\data\\stationData\\station_to_station.csv";

    // Prevent flooding the console on large datasets
    private static final int MAX_ORDER_PRINT = 250;
    private static final int MAX_LIST_PRINT  = 500;
    private static final int MAX_EDGE_PRINT  = 500;

    public static void main(String[] args) throws IOException {

        Path csvPath = resolveCsvPath(args);

        printHeader("US11 - Directed Line Upgrade Plan");
        System.out.println("Input CSV : " + csvPath.toAbsolutePath());
        System.out.println();

        MapGraph<String, Double> g = new MapGraph<>(true);

        LoadStats stats = loadCsvIntoGraph(csvPath, g);

        printSection("DATA IMPORT");
        System.out.printf("Rows read (including header) : %d%n", stats.rowsRead);
        System.out.printf("Edges added                  : %d%n", stats.edgesAdded);
        System.out.printf("Rows skipped (malformed)     : %d%n", stats.rowsSkipped);
        System.out.println();

        printSection("GRAPH SUMMARY");
        System.out.printf("Graph type : %s%n", g.isDirected() ? "Directed" : "Undirected");
        System.out.printf("Vertices   : %d%n", g.numVertices());
        System.out.printf("Edges      : %d%n", g.numEdges());
        System.out.println();

        UpgradePlanResult<String, Double> result = DirectedUpgradePlanner.computePlan(g);

        if (!result.hasCycles()) {
            printSection("RESULT");
            System.out.println("Acyclic dependency graph detected.");
            System.out.println("A complete upgrade order exists.");
            System.out.println();

            printSection("UPGRADE ORDER (TOPOLOGICAL ORDER)");
            printNumbered(result.getOrder(), 1, MAX_ORDER_PRINT);
            System.out.println();

            printFooter("END - Complete schedule produced.");
            return;
        }

        // Cyclic case
        printSection("RESULT");
        System.out.println("Cyclic dependencies detected.");
        System.out.println("A complete upgrade order for all stations does not exist.");
        System.out.println();

        // Partial order: what can be scheduled before getting stuck
        List<String> partialOrder = kahnPartialOrder(g);

        printSection("PARTIAL UPGRADE ORDER (SCHEDULABLE STATIONS)");
        if (partialOrder.isEmpty()) {
            System.out.println("(none) - no station can be scheduled without resolving cycles first.");
        } else {
            printNumbered(partialOrder, 1, MAX_ORDER_PRINT);
        }
        System.out.println();

        // Cycle stations
        printSection("STATIONS INVOLVED IN CYCLES (SCC)");
        printBulletsSorted(result.getCycleStations(), MAX_LIST_PRINT);
        System.out.println();

        // Cycle edges
        printSection("DEPENDENCY LINKS INVOLVED IN CYCLES");
        printCycleEdges(result.getCycleEdges(), MAX_EDGE_PRINT);
        System.out.println();

        // Blocked stations (not scheduled in partial order)
        printSection("BLOCKED STATIONS (NOT SCHEDULED BY PARTIAL ORDER)");
        Set<String> blocked = new LinkedHashSet<>(g.vertices());
        blocked.removeAll(partialOrder);

        if (blocked.isEmpty()) {
            System.out.println("(none)");
        } else {
            printBulletsSorted(blocked, MAX_LIST_PRINT);
        }

        System.out.println();
        printFooter("END - Cycles must be resolved to produce a complete schedule.");
    }

    // -------------------------------------------------------------------------
    // Console UI helpers
    // -------------------------------------------------------------------------

    private static void printHeader(String title) {
        String line = "=".repeat(72);
        System.out.println(line);
        System.out.println(center(title, 72));
        System.out.println(line);
    }

    private static void printSection(String title) {
        System.out.println("-".repeat(72));
        System.out.println(title);
        System.out.println("-".repeat(72));
    }

    private static void printFooter(String message) {
        String line = "=".repeat(72);
        System.out.println(line);
        System.out.println(message);
        System.out.println(line);
    }

    private static String center(String s, int width) {
        if (s.length() >= width) return s;
        int left = (width - s.length()) / 2;
        int right = width - s.length() - left;
        return " ".repeat(left) + s + " ".repeat(right);
    }

    private static void printNumbered(List<String> items, int start, int maxLines) {
        int i = start;
        int printed = 0;

        for (String s : items) {
            System.out.printf("%4d) %s%n", i++, s);
            printed++;
            if (printed >= maxLines) {
                System.out.printf("... output truncated (total items: %d)%n", items.size());
                return;
            }
        }

        if (items.isEmpty()) System.out.println("(empty)");
    }

    private static void printBulletsSorted(Collection<String> items, int maxLines) {
        List<String> list = new ArrayList<>(items);
        list.sort(Comparator.naturalOrder());

        int printed = 0;
        for (String s : list) {
            System.out.println(" - " + s);
            printed++;
            if (printed >= maxLines) {
                System.out.printf("... output truncated (total items: %d)%n", list.size());
                return;
            }
        }

        if (list.isEmpty()) System.out.println("(empty)");
    }

    private static void printCycleEdges(List<Edge<String, Double>> edges, int maxLines) {
        int printed = 0;

        for (Edge<String, Double> e : edges) {
            Double w = e.getWeight();
            if (w != null) {
                System.out.printf(" * %s -> %s (length=%.3f)%n", e.getVOrig(), e.getVDest(), w);
            } else {
                System.out.printf(" * %s -> %s%n", e.getVOrig(), e.getVDest());
            }

            printed++;
            if (printed >= maxLines) {
                System.out.printf("... output truncated (total edges: %d)%n", edges.size());
                return;
            }
        }

        if (edges.isEmpty()) System.out.println("(empty)");
    }

    // -------------------------------------------------------------------------
    // CSV loading
    // -------------------------------------------------------------------------

    private static Path resolveCsvPath(String[] args) {
        if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank()) {
            return Paths.get(args[0]);
        }
        return Paths.get(DEFAULT_CSV_PATH);
    }

    private static LoadStats loadCsvIntoGraph(Path csvPath, MapGraph<String, Double> g) throws IOException {
        List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
        if (lines.isEmpty()) throw new IllegalArgumentException("CSV file is empty: " + csvPath);

        List<String> header = parseSemicolonCsvLine(lines.get(0));
        Map<String, Integer> col = new HashMap<>();
        for (int i = 0; i < header.size(); i++) col.put(header.get(i).trim(), i);

        int idxFromId   = requireCol(col, "Station van vertrek (id)");
        int idxFromName = requireCol(col, "Station van vertrek");
        int idxToId     = requireCol(col, "Aankomstation (id)");
        int idxToName   = requireCol(col, "Aankomststation");
        int idxLen      = requireCol(col, "Lengte");

        int edgesAdded = 0;
        int rowsSkipped = 0;

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null || line.isBlank()) continue;

            List<String> fields = parseSemicolonCsvLine(line);

            int neededMax = Math.max(idxLen, Math.max(idxToName, idxFromName));
            if (fields.size() <= neededMax) {
                rowsSkipped++;
                continue;
            }

            String fromId = fields.get(idxFromId).trim();
            String fromNm = fields.get(idxFromName).trim();
            String toId   = fields.get(idxToId).trim();
            String toNm   = fields.get(idxToName).trim();

            // Stable and unique station keys
            String fromKey = fromId + "-" + fromNm;
            String toKey   = toId + "-" + toNm;

            double length = parseDoubleSafe(fields.get(idxLen));

            boolean ok = g.addEdge(fromKey, toKey, length);
            if (ok) edgesAdded++;
        }

        return new LoadStats(lines.size(), edgesAdded, rowsSkipped);
    }

    private static int requireCol(Map<String, Integer> col, String name) {
        Integer idx = col.get(name);
        if (idx == null) {
            throw new IllegalArgumentException("Missing required column: '" + name + "'. Found: " + col.keySet());
        }
        return idx;
    }

    /**
     * Minimal CSV parser for semicolon-separated lines with quotes.
     * - Delimiter: ;
     * - Quote: "
     * - Supports escaped quotes "" inside quoted fields
     */
    private static List<String> parseSemicolonCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cur.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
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

    private static double parseDoubleSafe(String s) {
        if (s == null) return 0.0;
        String t = s.trim();
        if (t.isEmpty()) return 0.0;

        // Accept comma decimals if present
        t = t.replace(',', '.');

        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    private static final class LoadStats {
        final int rowsRead;
        final int edgesAdded;
        final int rowsSkipped;

        LoadStats(int rowsRead, int edgesAdded, int rowsSkipped) {
            this.rowsRead = rowsRead;
            this.edgesAdded = edgesAdded;
            this.rowsSkipped = rowsSkipped;
        }
    }

    // -------------------------------------------------------------------------
    // Kahn partial order (prefix): stations that can be scheduled before cycles block progress
    // -------------------------------------------------------------------------

    private static List<String> kahnPartialOrder(MapGraph<String, Double> g) {
        Map<String, Integer> indeg = new LinkedHashMap<>();
        for (String v : g.vertices()) indeg.put(v, 0);

        for (Edge<String, Double> e : g.edges()) {
            indeg.put(e.getVDest(), indeg.get(e.getVDest()) + 1);
        }

        ArrayDeque<String> q = new ArrayDeque<>();
        for (Map.Entry<String, Integer> entry : indeg.entrySet()) {
            if (entry.getValue() == 0) q.add(entry.getKey());
        }

        List<String> order = new ArrayList<>();
        while (!q.isEmpty()) {
            String v = q.remove();
            order.add(v);

            for (Edge<String, Double> out : g.outgoingEdges(v)) {
                String w = out.getVDest();
                int newDeg = indeg.get(w) - 1;
                indeg.put(w, newDeg);
                if (newDeg == 0) q.add(w);
            }
        }
        return order;
    }
}
