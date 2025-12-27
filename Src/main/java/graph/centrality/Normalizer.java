package graph.centrality;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Min-max normalization to [0,1].
 */
public final class Normalizer {

  private Normalizer() {}

  public static <V> Map<V, Double> minMax(Map<V, Double> values) {
    Objects.requireNonNull(values, "values must not be null");

    double min = Double.POSITIVE_INFINITY;
    double max = Double.NEGATIVE_INFINITY;

    for (double v : values.values()) {
      if (v < min) min = v;
      if (v > max) max = v;
    }

    Map<V, Double> norm = new HashMap<>();

    if (Double.compare(min, max) == 0) {
      for (V k : values.keySet()) norm.put(k, 0.0);
      return norm;
    }

    double denom = max - min;
    for (Map.Entry<V, Double> e : values.entrySet()) {
      norm.put(e.getKey(), (e.getValue() - min) / denom);
    }

    return norm;
  }
}
