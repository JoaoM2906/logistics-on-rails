package graph.centrality;

import java.util.Objects;

/**
 * DTO that stores centrality values for one vertex.
 *
 * @param <V> vertex type
 */
public final class CentralityResult<V> {

  private final V vertex;
  private final int degree;
  private final double strength;
  private final double betweenness;
  private final double harmonicCloseness;
  private final double hubScore;

  public CentralityResult(V vertex,
      int degree,
      double strength,
      double betweenness,
      double harmonicCloseness,
      double hubScore) {
    this.vertex = Objects.requireNonNull(vertex, "vertex must not be null");
    this.degree = degree;
    this.strength = strength;
    this.betweenness = betweenness;
    this.harmonicCloseness = harmonicCloseness;
    this.hubScore = hubScore;
  }

  public V getVertex() {
    return vertex;
  }

  public int getDegree() {
    return degree;
  }

  public double getStrength() {
    return strength;
  }

  public double getBetweenness() {
    return betweenness;
  }

  public double getHarmonicCloseness() {
    return harmonicCloseness;
  }

  public double getHubScore() {
    return hubScore;
  }

  @Override
  public String toString() {
    return "CentralityResult{" +
        "vertex=" + vertex +
        ", degree=" + degree +
        ", strength=" + strength +
        ", betweenness=" + betweenness +
        ", harmonicCloseness=" + harmonicCloseness +
        ", hubScore=" + hubScore +
        '}';
  }
}
