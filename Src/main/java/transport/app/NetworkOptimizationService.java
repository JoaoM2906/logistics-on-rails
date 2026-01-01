package transport.app;

import graph.Algorithms;
import graph.BellmanFordResult;
import graph.Edge;
import graph.Graph;
import warehouse.Domain.Station;
import warehouse.Infrastructure.GraphLoader;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Locale;


public class NetworkOptimizationService {

    private final Graph<Station, Double> g;
    private final Map<Integer, Station> stationById;

    public NetworkOptimizationService(String stationsFile, String stationToStationFile) {
        this.g = GraphLoader.loadDirectedCostGraph(stationsFile, stationToStationFile);
        this.stationById = new HashMap<>();
        for (Station s : g.vertices()) {
            stationById.put(s.getId(), s);
        }
    }

    public String runUS15(int fromStid, int toStid) {
        Station from = stationById.get(fromStid);
        Station to = stationById.get(toStid);

        if (from == null || to == null) {
            return "Invalid stid(s). Make sure both station IDs exist.";
        }

        BellmanFordResult<Station> res = Algorithms.shortestPathBellmanFord(g, from, to);

        if (!res.ok) return "Invalid input or graph state.";
        if (res.negativeCycle) {
            return formatNegativeCycle(res);
        }
        if (!res.reachable) {
            return "No path found between those stations.";
        }

        return formatPathAsExpected(res.path);
    }

    private String formatPathAsExpected(LinkedList<Station> path) {
        if (path == null || path.isEmpty()) return "No path.";

        StringBuilder sb = new StringBuilder();
        double acc = 0.0;

        sb.append("Shortest path (stid, accumulated cost)\n\n");

        // Departure
        Station first = path.getFirst();
        sb.append("Departure:\n");
        sb.append("(").append(first.getId())
                .append(", ").append(String.format(Locale.US, "%.2f", acc))
                .append(")\n\n");

        // Intermediate
        if (path.size() > 2) {
            sb.append("Intermediate stations:\n");
            for (int i = 1; i < path.size() - 1; i++) {
                Station prev = path.get(i - 1);
                Station cur = path.get(i);
                acc += g.edge(prev, cur).getWeight();

                sb.append("(").append(cur.getId())
                        .append(", ").append(String.format(Locale.US, "%.2f", acc))
                        .append(")\n");
            }
            sb.append("\n");
        }

        // Target
        Station last = path.getLast();
        acc += g.edge(path.get(path.size() - 2), last).getWeight();

        sb.append("Target:\n");
        sb.append("(").append(last.getId())
                .append(", ").append(String.format(Locale.US, "%.2f", acc))
                .append(")\n\n");

        sb.append("Total cost to target: ")
                .append(String.format(Locale.US, "%.2f", acc));
        sb.append("\nHops: ").append(path.size() - 1);

        return sb.toString();
    }



    private String formatNegativeCycle(BellmanFordResult<Station> res) {
        StringBuilder sb = new StringBuilder();

        sb.append("Negative cycle detected!\n\n");

        sb.append("Stations involved (stid - name):\n");
        for (Station s : res.cycleVertices) {
            sb.append(" - ").append(s.getId())
                    .append(" - ").append(s.getName())
                    .append("\n");
        }

        sb.append("\nEdges involved (u -> v, cost):\n");
        if (res.cycleEdges.isEmpty()) {
            sb.append(" (Could not reconstruct cycle edges)\n");
        } else {
            for (var e : res.cycleEdges) {
                sb.append(" - ")
                        .append(e.getVOrig().getId()).append(" -> ").append(e.getVDest().getId())
                        .append(" | cost=").append(String.format(Locale.US, "%.6f", e.getWeight()))
                        .append("\n");
            }
        }

        sb.append("\nNote: A negative cycle means the shortest path is undefined (can decrease indefinitely).");
        return sb.toString();
    }


    public String sampleStationsWithDegree(int n) {
        StringBuilder sb = new StringBuilder("Sample stations (stid - name) with outgoing connections:\n");

        int count = 0;
        for (Station s : g.vertices()) {
            int out = g.outDegree(s);
            if (out > 0) {
                sb.append(s.getId()).append(" - ").append(s.getName())
                        .append(" | out=").append(out).append("\n");
                count++;
                if (count >= n) break;
            }
        }

        if (count == 0) sb.append("(No stations with outgoing edges found)\n");
        return sb.toString();
    }
    public int[] findReachablePair() {
        for (Station from : g.vertices()) {
            if (g.outDegree(from) == 0) continue;

            for (Station to : g.vertices()) {
                if (from.equals(to)) continue;

                BellmanFordResult<Station> res = Algorithms.shortestPathBellmanFord(g, from, to);
                if (res.ok && res.reachable && !res.negativeCycle && res.path.size() >= 2) {
                    return new int[]{from.getId(), to.getId()};
                }
            }
        }
        return null;
    }

    public String findAnyNegativeCycleInDataset() {

        for (Station s : g.vertices()) {

            BellmanFordResult<Station> res = Algorithms.shortestPathBellmanFord(g, s, s);

            if (res != null && res.negativeCycle) {
                return formatNegativeCycle(res);
            }
        }

        return "No negative cycle was detected in the dataset (lines.csv).\n"
                + "Note: The dataset can contain negative edges without containing a negative cycle.";
    }


}
