package warehouse.Infrastructure;

import graph.Graph;
import graph.matrix.MatrixGraph;
// Import Mappers
import warehouse.Mappers.LineCsvMapper;
import warehouse.Mappers.StationCsvMapper;

import warehouse.Domain.Station;
import warehouse.Domain.Line;
// Note: ValidationError import is unused if you removed it from the logic below,
// but required if you keep the list declaration.
import warehouse.Infrastructure.ValidationError;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GraphLoader {

    public static Graph<Station, Double> loadGraph(String stationsFile, String linesFile) {
        // Create UNDIRECTED graph
        Graph<Station, Double> graph = new MatrixGraph<>(false);

        Map<Integer, Station> stationMap = new HashMap<>();
        List<ValidationError> errors = new ArrayList<>();

        try {
            // 1. Load Stations
            List<Station> stations = StationCsvMapper.readStationsWithQuotedCsv(stationsFile, errors);
            for (Station s : stations) {
                if (graph.addVertex(s)) {
                    stationMap.put(s.getId(), s);
                }
            }

            // 2. Load Lines
            List<Line> lines = LineCsvMapper.readLinesWithQuotedCsv(linesFile, errors);
            for (Line l : lines) {
                Station s1 = stationMap.get(l.getDepartureStationId());
                Station s2 = stationMap.get(l.getArrivalStationId());

                if (s1 != null && s2 != null) {
                    // Java now knows 'l' is a Line and finds the getDistance() method
                    graph.addEdge(s1, s2, l.getDistance());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return graph;
    }
}