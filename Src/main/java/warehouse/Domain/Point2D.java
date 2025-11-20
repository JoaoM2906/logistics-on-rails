package warehouse.Domain;
/**
 * Immutable 2D geographic point with tolerance-based equality.
 */
public class Point2D {

  private final double latitude;
  private final double longitude;
  private static final double EPSILON = 1e-9;

  public Point2D(double latitude, double longitude) {
    this.latitude = latitude;
    this.longitude = longitude;
  }

  public final double latitude() {
    return latitude;
  }

  public final double longitude() {
    return longitude;
  }

  public final boolean equalsWithTolerance(Point2D other) {
    if (other == null) return false;
    return Math.abs(this.latitude - other.latitude) < EPSILON &&
        Math.abs(this.longitude - other.longitude) < EPSILON;
  }

  @Override
  public String toString() {
    return String.format("(%.6f, %.6f)", latitude, longitude);
  }
}