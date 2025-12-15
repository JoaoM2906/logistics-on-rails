package warehouse.Tree;

import warehouse.Domain.EuropeanStation;
import warehouse.Domain.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * Balanced 2D KD-Tree built in bulk from pre-sorted lists
 * by latitude and longitude (coming from the USEI06 AVL trees).
 * <p>
 * Stations with the same coordinates are stored in the same node (bucket),
 * sorted by station name.
 */
public class KDTree2D {

  private KDNode root;
  private int nodeCount;
  private int height;
  private final List<Integer> bucketSizes;

  /**
   * Builds the KD-Tree from two lists:
   * - sortedByLatitude: sorted by latitude (and name as tie-breaker)
   * - sortedByLongitude: sorted by longitude (and name as tie-breaker)
   */
  public KDTree2D(List<EuropeanStation> sortedByLatitude, List<EuropeanStation> sortedByLongitude) {
    this.bucketSizes = new ArrayList<>();
    this.nodeCount = 0;

    if (sortedByLatitude == null || sortedByLatitude.isEmpty()) {
      this.root = null;
      this.height = -1;
      return;
    }

    long start = System.nanoTime();

    this.root = buildNode(0, sortedByLatitude, sortedByLongitude);

    analyzeTree();

    long elapsedMs = (System.nanoTime() - start) / 1_000_000;
    System.out.printf("KD-Tree built in %,d ms | Nodes: %,d | Height: %d%n",
        elapsedMs, nodeCount, height);
  }

  /**
   * Auxiliary structure to represent the result of a left/right partition.
   */
  private static final class SplitResult {
    private final List<EuropeanStation> left;
    private final List<EuropeanStation> right;

    private SplitResult(List<EuropeanStation> left, List<EuropeanStation> right) {
      this.left = left;
      this.right = right;
    }
  }

  /**
   * Recursively builds a node of the KD-tree.
   *
   * @param depth           current depth (0 at the root)
   * @param currentAxisList stations sorted by the axis used at this level
   * @param otherAxisList   stations sorted by the other axis
   */
  private KDNode buildNode(int depth,
      List<EuropeanStation> currentAxisList,
      List<EuropeanStation> otherAxisList) {

    if (currentAxisList == null || currentAxisList.isEmpty()) {
      return null;
    }

    boolean splitByLatitude = (depth % 2 == 0);

    int medianIndex = currentAxisList.size() / 2;
    EuropeanStation medianEuropeanStation = currentAxisList.get(medianIndex);

    KDNode node = new KDNode(medianEuropeanStation);
    nodeCount++;

    Point2D medianPoint = node.point;
    double medianCoord;
    if (splitByLatitude) {
      medianCoord = medianEuropeanStation.getLatitude();
    } else {
      medianCoord = medianEuropeanStation.getLongitude();
    }

    SplitResult primarySplit =
        splitPrimaryList(currentAxisList, node, medianEuropeanStation, medianPoint, medianCoord, splitByLatitude);

    SplitResult secondarySplit =
        splitSecondaryList(otherAxisList, medianEuropeanStation, medianPoint, medianCoord, splitByLatitude);


    node.left = buildNode(depth + 1, secondarySplit.left, primarySplit.left);
    node.right = buildNode(depth + 1, secondarySplit.right, primarySplit.right);

    return node;
  }

  /**
   * Partitions the primary list (sorted by the current axis) into left/right
   * and adds duplicates (same coordinates) to the node's bucket.
   */
  private SplitResult splitPrimaryList(List<EuropeanStation> currentAxisList,
      KDNode node,
      EuropeanStation medianEuropeanStation,
      Point2D medianPoint,
      double medianCoord,
      boolean splitByLatitude) {

    List<EuropeanStation> left = new ArrayList<>();
    List<EuropeanStation> right = new ArrayList<>();

    for (EuropeanStation europeanStation : currentAxisList) {
      if (europeanStation == medianEuropeanStation) {
        continue;
      }

      Point2D p = new Point2D(europeanStation.getLatitude(), europeanStation.getLongitude());

      if (medianPoint.equalsWithTolerance(p)) {
        node.addStation(europeanStation);
      } else {
        double coord;
        if (splitByLatitude) {
          coord = europeanStation.getLatitude();
        } else {
          coord = europeanStation.getLongitude();
        }

        if (coord < medianCoord) {
          left.add(europeanStation);
        } else {
          right.add(europeanStation);
        }
      }
    }

    return new SplitResult(left, right);
  }

  /**
   * Partitions the list sorted by the other axis (without reordering),
   * applying the same left/right division.
   */
  private SplitResult splitSecondaryList(List<EuropeanStation> otherAxisList,
      EuropeanStation medianEuropeanStation,
      Point2D medianPoint,
      double medianCoord,
      boolean splitByLatitude) {

    List<EuropeanStation> left = new ArrayList<>();
    List<EuropeanStation> right = new ArrayList<>();

    for (EuropeanStation europeanStation : otherAxisList) {
      if (europeanStation == medianEuropeanStation) {
        continue;
      }

      Point2D p = new Point2D(europeanStation.getLatitude(), europeanStation.getLongitude());
      if (medianPoint.equalsWithTolerance(p)) {
        continue;
      }

      double coord;
      if (splitByLatitude) {
        coord = europeanStation.getLatitude();
      } else {
        coord = europeanStation.getLongitude();
      }

      if (coord < medianCoord) {
        left.add(europeanStation);
      } else {
        right.add(europeanStation);
      }
    }

    return new SplitResult(left, right);
  }

  private void analyzeTree() {
    this.height = calculateHeight(root);
    collectBucketSizes(root);
  }

  private int calculateHeight(KDNode node) {
    if (node == null) {
      return -1;
    }
    int leftHeight = calculateHeight(node.left);
    int rightHeight = calculateHeight(node.right);
    return 1 + Math.max(leftHeight, rightHeight);
  }

  private void collectBucketSizes(KDNode node) {
    if (node == null) {
      return;
    }
    bucketSizes.add(node.bucketSize());
    collectBucketSizes(node.left);
    collectBucketSizes(node.right);
  }

  /**
   * Returns ALL DISTINCT bucket sizes (1, 2, 3, ...)
   * Required by USEI07.
   */
  public int[] getDistinctBucketSizes() {

    List<Integer> distinct = new ArrayList<>();

    for (int i = 0; i < bucketSizes.size(); i++) {
      int size = bucketSizes.get(i);

      boolean exists = false;
      for (int j = 0; j < distinct.size(); j++) {
        if (distinct.get(j) == size) {
          exists = true;
          break;
        }
      }

      if (!exists) {
        distinct.add(size);
      }
    }

    int[] result = new int[distinct.size()];
    for (int i = 0; i < distinct.size(); i++) {
      result[i] = distinct.get(i);
    }

    return result;
  }

  public KDNode root() {
    return root;
  }

  public int size() {
    return nodeCount;
  }

  public int height() {
    return height;
  }

  public List<Integer> bucketSizes() {
    return new ArrayList<>(bucketSizes);
  }



  // ============================================================
  //  Relatório (USEI07)
  // ============================================================

  public void printReport() {
    System.out.println("\n=== USEI07 – KD-Tree 2D Final Report ===");

    System.out.println("Total distinct geographic nodes : " + nodeCount);
    System.out.println("Tree height                     : " + height + " (balanced)");

    // Compute bucket statistics
    int totalBuckets = bucketSizes.size();
    int maxBucket = 0;
    int bucketsAbove1 = 0;

    for (int i = 0; i < totalBuckets; i++) {
      int size = bucketSizes.get(i);
      if (size > maxBucket) {
        maxBucket = size;
      }
      if (size > 1) {
        bucketsAbove1++;
      }
    }

    System.out.println("Buckets (geographic points)    : " + totalBuckets);
    System.out.println("Max bucket size                : " + maxBucket);

    if (bucketsAbove1 > 0) {
      System.out.println("Duplicate-coordinate buckets   : " + bucketsAbove1);
    } else {
      System.out.println("Duplicate-coordinate buckets   : none (all unique)");
    }

    double percentDup = 0.0;
    if (totalBuckets > 0) {
      percentDup = (bucketsAbove1 * 100.0) / totalBuckets;
    }

    System.out.print("Percentage with duplicates     : ");
    System.out.printf("%.4f%%\n", percentDup);

    // Distinct bucket sizes, como pede a USEI07
    int[] distinct = getDistinctBucketSizes();
    System.out.print("Distinct bucket sizes          : ");
    if (distinct.length == 0) {
      System.out.println("none");
    } else {
      for (int i = 0; i < distinct.length; i++) {
        System.out.print(distinct[i]);
        if (i < distinct.length - 1) {
          System.out.print(", ");
        }
      }
      System.out.println();
    }
    System.out.println("Construction method            : bulk-build using USEI06 AVL outputs");
    System.out.println("Bucket invariant               : stations sorted by name inside each bucket");

    System.out.println("===========================================\n");
  }

}
