package transport.app;

import graph.Edge;
import graph.algorithms.DirectedUpgradePlanner;
import graph.algorithms.UpgradePlanResult;
import graph.map.MapGraph;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class UpgradePlannerService {

    private static final int MAX_ORDER_TO_SHOW = 80; // topological order limit (UI)
    private final String csvPath;

    public UpgradePlannerService(String csvPath) {
        if (csvPath == null || csvPath.isBlank()) {
            throw new IllegalArgumentException("csvPath must not be null/blank");
        }
        this.csvPath = csvPath;
    }

    public String runUS11() {
        MapGraph<String, Double> g = new MapGraph<>(true);

        try {
            loadCsvIntoGraph(resolvePath(csvPath), g);
        } catch (Exception ex) {
            return "US11 - ERROR loading dataset\n"
                    + "Path: " + csvPath + "\n"
                    + "Reason: " + ex.getMessage();
        }

        UpgradePlanResult<String, Double> res = DirectedUpgradePlanner.computePlan(g);

        StringBuilder sb = new StringBuilder();
        sb.append("ESINF Sprint 3 - US11 (Upgrade Planner)\n");
        sb.append("Dataset: ").append(csvPath).append("\n\n");

        if (!res.hasCycles()) {
            // Expected: upgrade order
            sb.append("Upgrade order (topological):\n");

            List<String> order = res.getOrder();
            int shown = Math.min(order.size(), MAX_ORDER_TO_SHOW);

            for (int i = 0; i < shown; i++) {
                sb.append(String.format("%3d) %s%n", i + 1, order.get(i)));
            }
            if (order.size() > shown) {
                sb.append("\n(+").append(order.size() - shown).append(" more)\n");
            }

            return sb.toString();
        }

        // Expected: stations and edges involved in a detected cycle
        // IMPORTANT: do NOT sort stations, to preserve cycle order
        List<String> cycleStations = new ArrayList<>(res.getCycleStations());
        List<Edge<String, Double>> cycleEdges = new ArrayList<>(res.getCycleEdges());

        sb.append("Negative outcome: cycle detected.\n\n");
        sb.append("Stations involved in the detected cycle: ").append(cycleStations.size()).append("\n");
        sb.append("Edges involved in the detected cycle: ").append(cycleEdges.size()).append("\n\n");

        sb.append("Cycle (stations):\n");
        for (int i = 0; i < cycleStations.size(); i++) {
            sb.append(String.format("%3d) %s%n", i + 1, cycleStations.get(i)));
        }

        sb.append("\nCycle (edges):\n");
        for (Edge<String, Double> e : cycleEdges) {
            sb.append(" - ").append(e.getVOrig()).append(" -> ").append(e.getVDest());
            if (e.getWeight() != null) {
                sb.append(" (len=").append(e.getWeight()).append(")");
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // CSV loading
    // -------------------------------------------------------------------------

    private static Path resolvePath(String p) {
        return Paths.get(p);
    }

    private static void loadCsvIntoGraph(Path csvPath, MapGraph<String, Double> g) throws IOException {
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

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null || line.isBlank()) continue;

            List<String> fields = parseSemicolonCsvLine(line);

            int neededMax = Math.max(idxLen, Math.max(idxToName, idxFromName));
            if (fields.size() <= neededMax) continue;

            String fromId = fields.get(idxFromId).trim();
            String fromNm = fields.get(idxFromName).trim();
            String toId   = fields.get(idxToId).trim();
            String toNm   = fields.get(idxToName).trim();

            // stable & readable keys
            String fromKey = fromId + "-" + fromNm;
            String toKey   = toId + "-" + toNm;

            double length = parseDoubleSafe(fields.get(idxLen));

            g.addEdge(fromKey, toKey, length);
        }
    }

    private static int requireCol(Map<String, Integer> col, String name) {
        Integer idx = col.get(name);
        if (idx == null) {
            throw new IllegalArgumentException(
                    "Missing required column: '" + name + "'. Found: " + col.keySet()
            );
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

        // allow comma decimals
        t = t.replace(',', '.');

        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }
}
