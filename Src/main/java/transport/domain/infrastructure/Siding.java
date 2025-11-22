package transport.domain.infrastructure;
/**
 * Siding (linha de resguardo) associado a um segmento de via.
 * Representa uma derivação onde os comboios podem cruzar / estacionar.
 */
public class Siding {

  private final LineSegment lineSegment;
  private final double positionMeters;
  private final double lengthMeters;

  public Siding(LineSegment lineSegment,
      double positionMeters,
      double lengthMeters) {
    this.lineSegment = lineSegment;
    this.positionMeters = positionMeters;
    this.lengthMeters = lengthMeters;
  }

  public LineSegment getLineSegment() {
    return lineSegment;
  }

  public double getPositionMeters() {
    return positionMeters;
  }

  public double getLengthMeters() {
    return lengthMeters;
  }
}
