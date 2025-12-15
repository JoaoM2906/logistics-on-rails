package warehouse.Tree;

import org.junit.jupiter.api.Test;
import warehouse.Domain.EuropeanStation;
import warehouse.Domain.Point2D;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link KDNode}.
 */
class KDNodeTest {

  private static final double LISBON_LAT = 38.71667;
  private static final double LISBON_LON = -9.13333;

  private static final double PORTO_LAT = 41.14961;
  private static final double PORTO_LON = -8.61099;

  // Helper para criar estações de forma compacta
  private EuropeanStation station(String name, double lat, double lon) {
    return new EuropeanStation(
        "PT",                  // country
        "Europe/Lisbon",       // timeZone
        "WET",                 // timeZoneGroup
        name,                  // station name
        lat,
        lon,
        false,                 // isCity
        false,                 // isMainStation
        false                  // isAirport
    );
  }

  @Test
  void constructorInitializesPointAndBucketWithSingleStation() {
    // Arrange
    EuropeanStation lisbon = station("Lisboa - Santa Apolónia", LISBON_LAT, LISBON_LON);

    // Act
    KDNode node = new KDNode(lisbon);

    // Assert
    Point2D p = node.point;
    assertEquals(LISBON_LAT, p.latitude(), 0.0, "Latitude in node point must match station latitude");
    assertEquals(LISBON_LON, p.longitude(), 0.0, "Longitude in node point must match station longitude");

    List<EuropeanStation> europeanStations = node.getStations();
    assertEquals(1, europeanStations.size(), "New node must start with a single station in the bucket");
    assertSame(lisbon, europeanStations.get(0), "Bucket must contain the station passed to the constructor");

    assertNull(node.left, "Left child must be null on construction");
    assertNull(node.right, "Right child must be null on construction");
  }

  @Test
  void addStationWithMatchingCoordinatesAddsToBucketInNameOrder() {
    // Arrange
    EuropeanStation base = station("Lisboa - Santa Apolónia", LISBON_LAT, LISBON_LON);
    KDNode node = new KDNode(base);

    EuropeanStation alpha = station("Alpha Station", LISBON_LAT, LISBON_LON);
    EuropeanStation charlie = station("Charlie Station", LISBON_LAT, LISBON_LON);
    EuropeanStation bravo = station("Bravo Station", LISBON_LAT, LISBON_LON);

    // Act (ordem de inserção propositadamente desordenada)
    node.addStation(charlie);
    node.addStation(alpha);
    node.addStation(bravo);

    // Assert
    List<EuropeanStation> europeanStations = node.getStations();
    assertEquals(4, europeanStations.size(), "Bucket size should reflect all stations with same coordinates");

    assertEquals("Alpha Station", europeanStations.get(0).getName());
    assertEquals("Bravo Station", europeanStations.get(1).getName());
    assertEquals("Charlie Station", europeanStations.get(2).getName());
    assertEquals("Lisboa - Santa Apolónia", europeanStations.get(3).getName());
  }

  @Test
  void addStationWithSameNameIsInsertedBeforeFirstGreaterOrEqualName() {
    // Arrange
    EuropeanStation base = station("Bravo", LISBON_LAT, LISBON_LON);
    KDNode node = new KDNode(base);

    EuropeanStation bravo2 = station("Bravo", LISBON_LAT, LISBON_LON);
    EuropeanStation charlie = station("Charlie", LISBON_LAT, LISBON_LON);

    // Act
    node.addStation(charlie);
    node.addStation(bravo2);

    // Assert
    List<EuropeanStation> europeanStations = node.getStations();
    assertEquals(3, europeanStations.size());

    // A lógica actual insere o novo "Bravo" antes do primeiro nome >= "Bravo"
    assertEquals("Bravo", europeanStations.get(0).getName());
    assertEquals("Bravo", europeanStations.get(1).getName());
    assertEquals("Charlie", europeanStations.get(2).getName());
  }

  @Test
  void addStationWithinToleranceIsAcceptedInBucket() {
    // Arrange
    EuropeanStation base = station("Base", LISBON_LAT, LISBON_LON);
    KDNode node = new KDNode(base);

    // diferença menor que EPSILON (1e-9), portanto dentro da tolerância
    double tinyDelta = 1e-10;
    EuropeanStation nearlySame = station(
        "Nearly Same",
        LISBON_LAT + tinyDelta,
        LISBON_LON - tinyDelta
    );

    // Act
    node.addStation(nearlySame);

    // Assert
    List<EuropeanStation> europeanStations = node.getStations();
    assertEquals(2, europeanStations.size(), "Station within Point2D tolerance must be accepted in the same bucket");

    // manual check
    boolean found = false;
    for (EuropeanStation s : europeanStations) {
      if ("Nearly Same".equals(s.getName())) {
        found = true;
        break;
      }
    }

    assertTrue(found, "Bucket must contain station added within tolerance");
  }

  @Test
  void addStationWithDifferentCoordinatesThrowsIllegalArgumentException() {
    // Arrange
    EuropeanStation lisbon = station("Lisboa", LISBON_LAT, LISBON_LON);
    KDNode node = new KDNode(lisbon);

    EuropeanStation porto = station("Porto", PORTO_LAT, PORTO_LON);

    // Act + Assert
    IllegalArgumentException ex = assertThrows(
        IllegalArgumentException.class,
        () -> node.addStation(porto),
        "Adding a station with different coordinates must throw IllegalArgumentException"
    );

    assertEquals("Station coordinates do not match node", ex.getMessage(),
        "Exception message should clearly describe the coordinate mismatch");
  }

  @Test
  void getStationsReturnsDefensiveCopy() {
    // Arrange
    EuropeanStation base = station("Base", LISBON_LAT, LISBON_LON);
    KDNode node = new KDNode(base);

    EuropeanStation s1 = station("S1", LISBON_LAT, LISBON_LON);
    node.addStation(s1);

    int originalSize = node.getStations().size();

    // Act
    List<EuropeanStation> external = node.getStations();
    external.clear(); // tentar mexer na lista devolvida

    // Assert
    assertEquals(originalSize, node.getStations().size(),
        "Modifying the list returned by getStations must not affect internal bucket");
  }
}
