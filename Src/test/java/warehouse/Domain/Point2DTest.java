package warehouse.Domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Point2D}.
 */
class Point2DTest {

  // Mock coordinates
  private static final double LISBON_LAT = 38.71667;
  private static final double LISBON_LON = -9.13333;

  private static final double PORTO_LAT = 41.14961;
  private static final double PORTO_LON = -8.61099;

  @Test
  void constructorStoresLatitudeAndLongitude() {
    // Arrange
    double latitude = LISBON_LAT;
    double longitude = LISBON_LON;

    // Act
    Point2D point = new Point2D(latitude, longitude);

    // Assert
    assertEquals(latitude, point.latitude(), 0.0);
    assertEquals(longitude, point.longitude(), 0.0);
  }

  @Test
  void equalsWithToleranceReturnsTrueForExactlySameCoordinates() {
    // Arrange
    Point2D p1 = new Point2D(LISBON_LAT, LISBON_LON);
    Point2D p2 = new Point2D(LISBON_LAT, LISBON_LON);

    // Act
    boolean result = p1.equalsWithTolerance(p2);

    // Assert
    assertTrue(result, "Points with exactly the same coordinates must be equal within tolerance");
  }

  @Test
  void equalsWithToleranceReturnsTrueWhenDifferenceIsSmallerThanEpsilon() {
    // Arrange
    double tinyDelta = 1e-10;

    Point2D base = new Point2D(LISBON_LAT, LISBON_LON);
    Point2D slightlyDifferent = new Point2D(
        LISBON_LAT + tinyDelta,
        LISBON_LON - tinyDelta
    );

    // Act
    boolean result = base.equalsWithTolerance(slightlyDifferent);

    // Assert
    assertTrue(result, "Difference smaller than EPSILON should be considered equal");
  }

  @Test
  void equalsWithToleranceReturnsFalseWhenDifferenceIsGreaterThanEpsilon() {
    // Arrange
    double delta = 2e-9;

    Point2D base = new Point2D(LISBON_LAT, LISBON_LON);
    Point2D different = new Point2D(
        LISBON_LAT + delta,
        LISBON_LON
    );

    // Act
    boolean result = base.equalsWithTolerance(different);

    // Assert
    assertFalse(result, "Difference greater than EPSILON should NOT be considered equal");
  }

  @Test
  void equalsWithToleranceReturnsFalseWhenDifferenceIsExactlyEpsilon() {
    // Arrange
    double epsilon = 1e-9;
    double boundaryLat = Math.nextUp(LISBON_LAT + epsilon);

    Point2D base = new Point2D(LISBON_LAT, LISBON_LON);
    Point2D boundary = new Point2D(
        boundaryLat,
        LISBON_LON
    );

    // Act
    boolean result = base.equalsWithTolerance(boundary);

    // Assert
    assertFalse(result,
        "When difference equals EPSILON, comparison should be false (strict < EPSILON)");
  }

  @Test
  void equalsWithToleranceReturnsFalseWhenOtherIsNull() {
    // Arrange
    Point2D point = new Point2D(PORTO_LAT, PORTO_LON);

    // Act
    boolean result = point.equalsWithTolerance(null);

    // Assert
    assertFalse(result, "Comparison with null should always be false");
  }

  @Test
  void equalsWithToleranceReturnsFalseForClearlyDifferentPoints() {
    // Arrange
    Point2D lisbon = new Point2D(LISBON_LAT, LISBON_LON);
    Point2D porto = new Point2D(PORTO_LAT, PORTO_LON);

    // Act
    boolean result = lisbon.equalsWithTolerance(porto);

    // Assert
    assertFalse(result, "Lisbon and Porto coordinates should not be equal even with tolerance");
  }

  @Test
  void toStringFormatsLatitudeAndLongitudeWithSixDecimalPlaces() {
    // Arrange
    Point2D point = new Point2D(12.3456789, -98.7654321);

    // Act
    String text = point.toString();

    // Assert
    // Esperado: "(12.345679, -98.765432)" (arredondado a 6 casas decimais)
    assertEquals("(12.345679, -98.765432)", text);
  }
}
