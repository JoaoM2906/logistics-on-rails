package graph.centrality;

import graph.Edge;
import graph.Graph;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.ToDoubleFunction;

/**
 * Degree and strength (weighted degree) calculators.
 */
public final class DegreeStrengthCalculator {

  private DegreeStrengthCalculator() {}

  public static <V, E> Map<V, Integer> degree(Graph<V, E> g) {
    Objects.requireNonNull(g, "graph must not be null");

    Map<V, Integer> result = new HashMap<>();
    for (V v : g.vertices()) {
      result.put(v, g.adjVertices(v).size());
    }
    return result;
  }

  /**
   * Strength(v) = sum of weights of outgoing edges from v.
   * In ESINF undirected graphs, each undirected edge is stored twice (A->B and B->A),
   * but outgoingEdges(v) still corresponds to the incident edges of v.
   */
  public static <V, E> Map<V, Double> strength(Graph<V, E> g, ToDoubleFunction<E> weightExtractor) {
    Objects.requireNonNull(g, "graph must not be null");
    Objects.requireNonNull(weightExtractor, "weightExtractor must not be null");

    Map<V, Double> result = new HashMap<>();
    for (V v : g.vertices()) {
      double sum = 0.0;
      for (Edge<V, E> e : g.outgoingEdges(v)) {
        sum += weightExtractor.applyAsDouble(e.getWeight());
      }
      result.put(v, sum);
    }
    return result;
  }
}
