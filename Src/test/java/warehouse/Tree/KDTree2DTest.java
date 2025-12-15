package warehouse.Tree;

import org.junit.jupiter.api.Test;
import warehouse.Domain.EuropeanStation;
import warehouse.Domain.Point2D;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link KDTree2D}.
 */
class KDTree2DTest {

  private EuropeanStation station(String name, double lat, double lon) {
    return new EuropeanStation(
        "PT",                // country
        "Europe/Lisbon",     // timeZone
        "WET",               // timeZoneGroup
        name,
        lat,
        lon,
        false,               // isCity
        false,               // isMainStation
        false                // isAirport
    );
  }

  @Test
  void constructorWithEmptyOrNullLatitudeListCreatesEmptyTree() {
    // Empty list
    List<EuropeanStation> empty = new ArrayList<>();
    KDTree2D treeEmpty = new KDTree2D(empty, empty);

    assertNull(treeEmpty.root(), "Root must be null when latitude list is empty");
    assertEquals(0, treeEmpty.size(), "Size must be 0 for an empty tree");
    assertEquals(-1, treeEmpty.height(), "Height must be -1 for an empty tree");
    assertTrue(treeEmpty.bucketSizes().isEmpty(), "bucketSizes must be empty for an empty tree");
    assertEquals(0, treeEmpty.getDistinctBucketSizes().length,
        "getDistinctBucketSizes must return an empty array for an empty tree");

    // Null list
    KDTree2D treeNull = new KDTree2D(null, null);

    assertNull(treeNull.root(), "Root must be null when latitude list is null");
    assertEquals(0, treeNull.size(), "Size must be 0 when constructed with null latitude list");
    assertEquals(-1, treeNull.height(), "Height must be -1 when constructed with null latitude list");
    assertTrue(treeNull.bucketSizes().isEmpty(), "bucketSizes must be empty when constructed with null latitude list");
    assertEquals(0, treeNull.getDistinctBucketSizes().length,
        "getDistinctBucketSizes must return an empty array for null latitude list");
  }

  @Test
  void singleStationTreeHasOneNodeHeightZeroAndBucketSizeOne() {
    // Arrange
    EuropeanStation s = station("Only", 10.0, 20.0);
    List<EuropeanStation> byLat = new ArrayList<>();
    List<EuropeanStation> byLon = new ArrayList<>();
    byLat.add(s);
    byLon.add(s);

    // Act
    KDTree2D tree = new KDTree2D(byLat, byLon);

    // Assert
    assertNotNull(tree.root(), "Root must not be null for a single-station tree");
    assertEquals(1, tree.size(), "Size must be 1 when there is a single distinct station");
    assertEquals(0, tree.height(), "Height must be 0 for a single-node tree");

    KDNode root = tree.root();
    assertNull(root.left, "Single-node tree must have null left child");
    assertNull(root.right, "Single-node tree must have null right child");
    assertEquals(1, root.bucketSize(), "Root bucket must contain exactly one station");

    List<Integer> bucketSizes = tree.bucketSizes();
    assertEquals(1, bucketSizes.size(), "There must be exactly one bucket size recorded");
    assertEquals(1, (int) bucketSizes.get(0), "The only bucket size must be 1");

    int[] distinct = tree.getDistinctBucketSizes();
    assertEquals(1, distinct.length, "There must be exactly one distinct bucket size");
    assertEquals(1, distinct[0], "The only distinct bucket size must be 1");

    Point2D p = root.point;
    assertEquals(10.0, p.latitude(), 0.0, "Root latitude must match station latitude");
    assertEquals(20.0, p.longitude(), 0.0, "Root longitude must match station longitude");
  }

  @Test
  void threeDistinctStationsProduceBalancedTreeWithThreeNodes() {
    // Arrange
    EuropeanStation a = station("A", 0.0, 0.0);
    EuropeanStation b = station("B", 1.0, 1.0);
    EuropeanStation c = station("C", 2.0, 2.0);

    List<EuropeanStation> byLat = new ArrayList<>();
    byLat.add(a);
    byLat.add(b);
    byLat.add(c);

    List<EuropeanStation> byLon = new ArrayList<>();
    byLon.add(a);
    byLon.add(b);
    byLon.add(c);

    // Act
    KDTree2D tree = new KDTree2D(byLat, byLon);

    // Assert
    assertEquals(3, tree.size(), "Tree must contain 3 distinct geographic nodes");
    assertEquals(1, tree.height(), "Balanced 3-node tree must have height 1");

    List<Integer> bucketSizes = tree.bucketSizes();
    assertEquals(3, bucketSizes.size(), "There must be one bucket per node");
    for (int i = 0; i < bucketSizes.size(); i++) {
      assertEquals(1, (int) bucketSizes.get(i), "All buckets must have size 1 when there are no duplicates");
    }

    int[] distinct = tree.getDistinctBucketSizes();
    assertEquals(1, distinct.length, "There must be exactly one distinct bucket size");
    assertEquals(1, distinct[0], "The only distinct bucket size must be 1");
  }

  @Test
  void duplicateCoordinatesAreStoredInSameBucketAndDistinctBucketSizesReflectThat() {
    // Arrange
    EuropeanStation zulu = station("Zulu", 0.0, 0.0);

    EuropeanStation alpha = station("Alpha", 10.0, 20.0);
    EuropeanStation bravo = station("Bravo", 10.0, 20.0);
    EuropeanStation charlie = station("Charlie", 10.0, 20.0);

    // Listas pré-ordenadas por latitude e longitude (nome como tie-breaker para empates)
    List<EuropeanStation> byLat = new ArrayList<>();
    byLat.add(zulu);   // lat 0
    byLat.add(alpha);  // lat 10
    byLat.add(bravo);  // lat 10
    byLat.add(charlie);// lat 10

    List<EuropeanStation> byLon = new ArrayList<>();
    byLon.add(zulu);   // lon 0
    byLon.add(alpha);  // lon 20
    byLon.add(bravo);  // lon 20
    byLon.add(charlie);// lon 20

    // Act
    KDTree2D tree = new KDTree2D(byLat, byLon);

    // Assert
    assertEquals(2, tree.size(), "There must be 2 distinct geographic nodes (0,0) and (10,20)");

    List<Integer> bucketSizes = tree.bucketSizes();
    assertEquals(2, bucketSizes.size(), "There must be one bucket per geographic node");

    boolean hasBucketSize1 = false;
    boolean hasBucketSize3 = false;
    for (int i = 0; i < bucketSizes.size(); i++) {
      int size = bucketSizes.get(i);
      if (size == 1) {
        hasBucketSize1 = true;
      } else if (size == 3) {
        hasBucketSize3 = true;
      }
    }

    assertTrue(hasBucketSize1, "There must be a bucket with size 1 (for Zulu)");
    assertTrue(hasBucketSize3, "There must be a bucket with size 3 (for Alpha, Bravo, Charlie)");

    int[] distinct = tree.getDistinctBucketSizes();
    assertEquals(2, distinct.length, "There must be exactly two distinct bucket sizes");

    boolean found1 = false;
    boolean found3 = false;
    for (int i = 0; i < distinct.length; i++) {
      if (distinct[i] == 1) {
        found1 = true;
      } else if (distinct[i] == 3) {
        found3 = true;
      }
    }

    assertTrue(found1, "Distinct bucket sizes must include 1");
    assertTrue(found3, "Distinct bucket sizes must include 3");
  }

  @Test
  void bucketSizesReturnsDefensiveCopy() {
    // Arrange
    EuropeanStation s = station("Only", 10.0, 20.0);
    List<EuropeanStation> byLat = new ArrayList<>();
    List<EuropeanStation> byLon = new ArrayList<>();
    byLat.add(s);
    byLon.add(s);

    KDTree2D tree = new KDTree2D(byLat, byLon);

    List<Integer> first = tree.bucketSizes();
    assertEquals(1, first.size(), "Initial bucketSizes must contain one element");

    // Act: tentar modificar a lista devolvida
    first.clear();

    // Assert: o estado interno da árvore não pode ter sido afetado
    List<Integer> second = tree.bucketSizes();
    assertEquals(1, second.size(), "Clearing external list must not affect internal bucketSizes");
    assertEquals(1, (int) second.get(0), "Internal bucket size must remain unchanged");
  }


}
