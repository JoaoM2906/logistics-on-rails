package graph.centrality;

import graph.Edge;
import graph.Graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.function.ToDoubleFunction;

/**
 * Betweenness centrality using a weighted Brandes-style approach.
 * Assumes non-negative edge weights.
 */
public final class BetweennessCentralityCalculator {

  private BetweennessCentralityCalculator() {}

  public static <V, E> Map<V, Double> compute(Graph<V, E> g, ToDoubleFunction<E> weightExtractor) {
    Objects.requireNonNull(g, "graph must not be null");
    Objects.requireNonNull(weightExtractor, "weightExtractor must not be null");

    List<V> verts = g.vertices();
    Map<V, Double> cb = new HashMap<>();
    for (V v : verts) cb.put(v, 0.0);

    for (V s : verts) {
      Deque<V> stack = new ArrayDeque<V>();

      Map<V, List<V>> pred = new HashMap<>();
      Map<V, Double> sigma = new HashMap<>();
      Map<V, Double> dist = new HashMap<>();

      for (V v : verts) {
        pred.put(v, new ArrayList<V>());
        sigma.put(v, 0.0);
        dist.put(v, Double.POSITIVE_INFINITY);
      }

      sigma.put(s, 1.0);
      dist.put(s, 0.0);

      PriorityQueue<NodeDist<V>> pq =
          new PriorityQueue<>(Comparator.comparingDouble(new java.util.function.ToDoubleFunction<NodeDist<V>>() {
            @Override
            public double applyAsDouble(NodeDist<V> nd) {
              return nd.dist;
            }
          }));
      pq.add(new NodeDist<V>(s, 0.0));

      while (!pq.isEmpty()) {
        NodeDist<V> cur = pq.poll();
        V v = cur.node;

        if (cur.dist > dist.get(v)) continue; // stale entry

        stack.push(v);

        for (Edge<V, E> e : g.outgoingEdges(v)) {
          V w = e.getVDest();

          double wgt = weightExtractor.applyAsDouble(e.getWeight());
          if (wgt < 0.0) {
            throw new IllegalArgumentException("Negative weights are not allowed.");
          }

          double cand = dist.get(v) + wgt;
          double current = dist.get(w);

          if (cand < current) {
            dist.put(w, cand);
            pq.add(new NodeDist<V>(w, cand));

            sigma.put(w, sigma.get(v));
            pred.get(w).clear();
            pred.get(w).add(v);

          } else if (Double.compare(cand, current) == 0) {
            sigma.put(w, sigma.get(w) + sigma.get(v));
            pred.get(w).add(v);
          }
        }
      }

      Map<V, Double> delta = new HashMap<>();
      for (V v : verts) delta.put(v, 0.0);

      while (!stack.isEmpty()) {
        V w = stack.pop();
        for (V v : pred.get(w)) {
          double coeff = (sigma.get(v) / sigma.get(w)) * (1.0 + delta.get(w));
          delta.put(v, delta.get(v) + coeff);
        }
        if (!w.equals(s)) {
          cb.put(w, cb.get(w) + delta.get(w));
        }
      }
    }

    // Undirected graphs count each pair twice
    if (!g.isDirected()) {
      for (V v : cb.keySet()) {
        cb.put(v, cb.get(v) / 2.0);
      }
    }

    return cb;
  }

  private static final class NodeDist<V> {
    private final V node;
    private final double dist;

    private NodeDist(V node, double dist) {
      this.node = node;
      this.dist = dist;
    }
  }
}
