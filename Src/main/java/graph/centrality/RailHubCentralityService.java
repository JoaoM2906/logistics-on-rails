package graph.centrality;

import graph.Graph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BinaryOperator;
import java.util.function.ToDoubleFunction;

/**
 * Computes centralities and returns a ranked list by HubScore.
 */
public final class RailHubCentralityService {

  private RailHubCentralityService() {}

  public static <V, E> List<CentralityResult<V>> computeAndRank(Graph<V, E> g,
      Comparator<E> distanceComparator,
      BinaryOperator<E> distanceSum,
      E distanceZero,
      ToDoubleFunction<E> distanceToDouble,
      ToDoubleFunction<E> capacityToDouble) {

    Objects.requireNonNull(g, "graph must not be null");

    Map<V, Integer> degree = DegreeStrengthCalculator.degree(g);
    Map<V, Double> strength = DegreeStrengthCalculator.strength(g, capacityToDouble);
    Map<V, Double> harmonic = HarmonicClosenessCalculator.compute(g, distanceComparator, distanceSum, distanceZero, distanceToDouble);
    Map<V, Double> betweenness = BetweennessCentralityCalculator.compute(g, distanceToDouble);

    Map<V, Double> strengthN = Normalizer.minMax(strength);
    Map<V, Double> harmonicN = Normalizer.minMax(harmonic);
    Map<V, Double> betweennessN = Normalizer.minMax(betweenness);

    List<CentralityResult<V>> results = new ArrayList<>();

    for (V v : g.vertices()) {
      double hubScore = 0.35 * betweennessN.get(v)
          + 0.35 * harmonicN.get(v)
          + 0.30 * strengthN.get(v);

      results.add(new CentralityResult<V>(
          v,
          degree.get(v),
          strength.get(v),
          betweenness.get(v),
          harmonic.get(v),
          hubScore
      ));
    }

    results.sort(new java.util.Comparator<CentralityResult<V>>() {
      @Override
      public int compare(CentralityResult<V> a, CentralityResult<V> b) {
        return Double.compare(b.getHubScore(), a.getHubScore());
      }
    });

    return results;
  }
}
