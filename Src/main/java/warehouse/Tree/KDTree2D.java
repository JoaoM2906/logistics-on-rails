package warehouse.Tree;

import warehouse.Domain.Point2D;
import warehouse.Domain.Station;

import java.util.ArrayList;
import java.util.List;

/**
 * KD-Tree 2D balanceada construída em bulk a partir de listas pré-ordenadas
 * por latitude e longitude (vindas das árvores AVL da USEI06).
 * <p>
 * Estações com coordenadas iguais ficam no mesmo nó (bucket),
 * ordenadas por nome de estação.
 */
public class KDTree2D {

  private KDNode root;
  private int nodeCount;
  private int height;
  private final List<Integer> bucketSizes;

  /**
   * Constrói a KD-Tree a partir de duas listas:
   * - sortedByLatitude: ordenada por latitude (e nome como tie-breaker)
   * - sortedByLongitude: ordenada por longitude (e nome como tie-breaker)
   */
  public KDTree2D(List<Station> sortedByLatitude, List<Station> sortedByLongitude) {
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
   * Estrutura auxiliar para representar o resultado de uma partição em esquerda/direita.
   */
  private static final class SplitResult {
    private final List<Station> left;
    private final List<Station> right;

    private SplitResult(List<Station> left, List<Station> right) {
      this.left = left;
      this.right = right;
    }
  }

  /**
   * Constrói recursivamente um nó da KD-tree.
   *
   * @param depth           profundidade atual (0 na raiz)
   * @param currentAxisList estações ordenadas pelo eixo usado neste nível
   * @param otherAxisList   estações ordenadas pelo outro eixo
   */
  private KDNode buildNode(int depth,
                           List<Station> currentAxisList,
                           List<Station> otherAxisList) {

    if (currentAxisList == null || currentAxisList.isEmpty()) {
      return null;
    }

    boolean splitByLatitude = (depth % 2 == 0);

    // 1. Escolher mediana
    int medianIndex = currentAxisList.size() / 2;
    Station medianStation = currentAxisList.get(medianIndex);

    KDNode node = new KDNode(medianStation);
    nodeCount++;

    Point2D medianPoint = node.point;
    double medianCoord;
    if (splitByLatitude) {
      medianCoord = medianStation.getLatitude();
    } else {
      medianCoord = medianStation.getLongitude();
    }

    // 2. Particionar lista principal: preenche bucket e divide em left/right
    SplitResult primarySplit =
            splitPrimaryList(currentAxisList, node, medianStation, medianPoint, medianCoord, splitByLatitude);

    // 3. Particionar lista do outro eixo: só divide em left/right
    SplitResult secondarySplit =
            splitSecondaryList(otherAxisList, medianStation, medianPoint, medianCoord, splitByLatitude);

    // 4. Próximo nível: alternamos o eixo.
    //    A lista "secondary" é a principal na recursão.
    node.left = buildNode(depth + 1, secondarySplit.left, primarySplit.left);
    node.right = buildNode(depth + 1, secondarySplit.right, primarySplit.right);

    return node;
  }

  /**
   * Particiona a lista principal (ordenada pelo eixo atual) em esquerda/direita
   * e adiciona duplicados (mesmas coordenadas) ao bucket do nó.
   */
  private SplitResult splitPrimaryList(List<Station> currentAxisList,
                                       KDNode node,
                                       Station medianStation,
                                       Point2D medianPoint,
                                       double medianCoord,
                                       boolean splitByLatitude) {

    List<Station> left = new ArrayList<>();
    List<Station> right = new ArrayList<>();

    for (Station station : currentAxisList) {
      if (station == medianStation) {
        continue;
      }

      Point2D p = new Point2D(station.getLatitude(), station.getLongitude());

      if (medianPoint.equalsWithTolerance(p)) {
        // Mesmas coordenadas: entra no bucket deste nó.
        node.addStation(station);
      } else {
        double coord;
        if (splitByLatitude) {
          coord = station.getLatitude();
        } else {
          coord = station.getLongitude();
        }

        if (coord < medianCoord) {
          left.add(station);
        } else {
          right.add(station);
        }
      }
    }

    return new SplitResult(left, right);
  }

  /**
   * Particiona a lista ordenada pelo outro eixo (sem reordenar),
   * aplicando a mesma divisão em esquerda/direita.
   */
  private SplitResult splitSecondaryList(List<Station> otherAxisList,
                                         Station medianStation,
                                         Point2D medianPoint,
                                         double medianCoord,
                                         boolean splitByLatitude) {

    List<Station> left = new ArrayList<>();
    List<Station> right = new ArrayList<>();

    for (Station station : otherAxisList) {
      if (station == medianStation) {
        continue;
      }

      Point2D p = new Point2D(station.getLatitude(), station.getLongitude());
      if (medianPoint.equalsWithTolerance(p)) {
        // Duplicado já tratado na lista principal.
        continue;
      }

      double coord;
      if (splitByLatitude) {
        coord = station.getLatitude();
      } else {
        coord = station.getLongitude();
      }

      if (coord < medianCoord) {
        left.add(station);
      } else {
        right.add(station);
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
