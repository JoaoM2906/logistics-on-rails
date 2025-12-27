package graph.centrality;

import graph.Algorithms;
import graph.Graph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Objects;
import java.util.function.BinaryOperator;
import java.util.function.ToDoubleFunction;

/**
 * Harmonic closeness centrality based on shortest path distances.
 */
public final class HarmonicClosenessCalculator {

  private HarmonicClosenessCalculator() {}

  public static <V, E> Map<V, Double> compute(Graph<V, E> g,
      Comparator<E> ce,
      BinaryOperator<E> sum,
      E zero,
      ToDoubleFunction<E> toDouble) {

    Objects.requireNonNull(g, "graph must not be null");
    Objects.requireNonNull(ce, "comparator must not be null");
    Objects.requireNonNull(sum, "sum operator must not be null");
    Objects.requireNonNull(zero, "zero must not be null");
    Objects.requireNonNull(toDouble, "toDouble must not be null");

    Map<V, Double> hc = new HashMap<>();

    for (V source : g.vertices()) {
      ArrayList<LinkedList<V>> paths = new ArrayList<>();
      ArrayList<E> dists = new ArrayList<>();

      Algorithms.shortestPaths(g, source, ce, sum, zero, paths, dists);

      double value = 0.0;
      for (E dist : dists) {
        double d = toDouble.applyAsDouble(dist);
        if (d > 0.0 && !Double.isInfinite(d)) {
          value += 1.0 / d;
        }
      }
      hc.put(source, value);
    }

    return hc;
  }
}
