package warehouse;

import graph.Graph;
import graph.centrality.BetweennessCentralityCalculator;
import graph.centrality.HarmonicClosenessCalculator;
import graph.centrality.Normalizer;
import org.junit.jupiter.api.Test;
import warehouse.Domain.Station;
import warehouse.Infrastructure.GraphLoader;

import java.io.FileWriter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class USEI13RailHubCentralityTest {

  final String STATIONS_FILE = "src/main/java/warehouse/data/stationData/stations.csv";
  final String LINES_FILE    = "src/main/java/warehouse/data/stationData/lines.csv";

  @Test
  void usei13_expectedReturns() throws Exception {

    Graph<Station, Double> g = GraphLoader.loadGraph(STATIONS_FILE, LINES_FILE);
    assertTrue(g.numVertices() > 0);

    /* ------------------ DEGREE & STRENGTH ------------------ */
    Map<Station, Integer> degree = new HashMap<>();
    Map<Station, Double> strength = new HashMap<>();

    for (Station s : g.vertices()) {
      int d = g.adjVertices(s).size();
      degree.put(s, d);
      strength.put(s, (double) d); // strength = degree
    }

    /* ------------------ HARMONIC CLOSENESS ------------------ */
    Map<Station, Double> harmonic =
        HarmonicClosenessCalculator.compute(
            g, Double::compare, Double::sum, 0.0, d -> d
        );

    /* ------------------ BETWEENNESS ------------------ */
    Map<Station, Double> betweenness =
        BetweennessCentralityCalculator.compute(g, d -> d);

    /* ------------------ NORMALIZATION ------------------ */
    Map<Station, Double> betwN = Normalizer.minMax(betweenness);
    Map<Station, Double> harmN = Normalizer.minMax(harmonic);
    Map<Station, Double> strN  = Normalizer.minMax(strength);

    /* ------------------ BUILD EXPECTED RETURNS ------------------ */
    List<String[]> rows = new ArrayList<>();

    for (Station s : g.vertices()) {
      double hubscore =
          0.35 * betwN.get(s)
              + 0.35 * harmN.get(s)
              + 0.30 * strN.get(s);

      rows.add(new String[] {
          String.valueOf(s.getId()),              // s2d
          s.getName(),                             // stname
          String.valueOf(degree.get(s)),           // degree
          String.valueOf(strength.get(s)),         // strength
          String.format(Locale.US,"%.6f", betweenness.get(s)),
          String.format(Locale.US,"%.6f", harmonic.get(s)),
          String.format(Locale.US,"%.6f", hubscore)
      });

      assertTrue(hubscore >= 0 && hubscore <= 1);
    }

    /* ------------------ SORT BY HUBSCORE ------------------ */
    rows.sort((a, b) ->
        Double.compare(
            Double.parseDouble(b[6]),
            Double.parseDouble(a[6])
        )
    );

    /* ------------------ EXPORT (Expected Returns) ------------------ */
    try (FileWriter fw = new FileWriter("usei13_expected_returns.csv")) {
      fw.write("s2d,stname,degree,strength,betweenness,harmonic_closeness,hubscore\n");
      for (String[] r : rows) {
        fw.write(String.join(",", r) + "\n");
      }
    }

    System.out.println("USEI13 → Expected Returns generated ✔");
  }
}
