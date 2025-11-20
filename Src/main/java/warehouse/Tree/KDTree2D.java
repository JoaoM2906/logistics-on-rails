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

    // Nível 0: dividimos por latitude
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
  //  USEI08 – Range search por área geográfica (lat/lon) + filtros
  // ============================================================

  /**
   * Pesquisa todas as estações dentro de um retângulo geográfico:
   * lat ∈ [latMin, latMax], lon ∈ [lonMin, lonMax], sem filtros adicionais.
   *
   * @param latMin latitude mínima (inclusive)
   * @param latMax latitude máxima (inclusive)
   * @param lonMin longitude mínima (inclusive)
   * @param lonMax longitude máxima (inclusive)
   * @return lista de estações que estão dentro da área
   */
  public List<Station> searchByArea(double latMin,
                                    double latMax,
                                    double lonMin,
                                    double lonMax) {
    return searchByArea(latMin, latMax, lonMin, lonMax, null, null, null);
  }

  /**
   * Pesquisa todas as estações dentro de um retângulo geográfico:
   * lat ∈ [latMin, latMax], lon ∈ [lonMin, lonMax],
   * com filtros opcionais:
   * <ul>
   *   <li>isCityFilter: se null, não filtra; se true/false, requer isCity == valor</li>
   *   <li>isMainStationFilter: se null, não filtra; se true/false, requer isMainStation == valor</li>
   *   <li>countryFilter: se null ou "ALL" (case-insensitive), não filtra; caso contrário, filtra por código de país</li>
   * </ul>
   *
   * "Search by Geographical Area".
   */
  public List<Station> searchByArea(double latMin,
                                    double latMax,
                                    double lonMin,
                                    double lonMax,
                                    Boolean isCityFilter,
                                    Boolean isMainStationFilter,
                                    String countryFilter) {

    List<Station> result = new ArrayList<>();

    if (root == null) {
      return result;
    }

    // Garantir que min <= max (robustez)
    if (latMin > latMax) {
      double tmp = latMin;
      latMin = latMax;
      latMax = tmp;
    }
    if (lonMin > lonMax) {
      double tmp = lonMin;
      lonMin = lonMax;
      lonMax = tmp;
    }

    // Normalizar countryFilter: "ALL" ou null => sem filtro
    String normalizedCountry = null;
    if (countryFilter != null && !countryFilter.trim().isEmpty()) {
      String trimmed = countryFilter.trim();
      if (!trimmed.equalsIgnoreCase("ALL")) {
        normalizedCountry = trimmed;
      }
    }

    rangeSearchRecursive(root, 0,
            latMin, latMax,
            lonMin, lonMax,
            isCityFilter,
            isMainStationFilter,
            normalizedCountry,
            result);

    return result;
  }

  /**
   * Função recursiva de range search num KD-Tree 2D com pruning:
   * <ul>
   *   <li>Depth par: split por latitude</li>
   *   <li>Depth ímpar: split por longitude</li>
   * </ul>
   */
  private void rangeSearchRecursive(KDNode node,
                                    int depth,
                                    double latMin,
                                    double latMax,
                                    double lonMin,
                                    double lonMax,
                                    Boolean isCityFilter,
                                    Boolean isMainStationFilter,
                                    String countryFilter,
                                    List<Station> out) {

    if (node == null) {
      return;
    }

    boolean splitByLatitude = (depth % 2 == 0);
    double lat = node.point.latitude();
    double lon = node.point.longitude();

    // 1) Se o ponto do nó está dentro da área, verificar o bucket
    if (lat >= latMin && lat <= latMax &&
            lon >= lonMin && lon <= lonMax) {

      List<Station> bucketStations = node.getStations();
      for (int i = 0; i < bucketStations.size(); i++) {
        Station s = bucketStations.get(i);
        if (matchesFilters(s, isCityFilter, isMainStationFilter, countryFilter)) {
          out.add(s);
        }
      }
    }

    // 2) Decidir para que lados devemos ir (pruning típico de KD-Tree)
    if (splitByLatitude) {
      // Divisão por latitude
      // Se o intervalo de pesquisa passa para o lado esquerdo (latMin <= lat do nó)
      if (latMin <= lat) {
        rangeSearchRecursive(node.left,
                depth + 1,
                latMin, latMax, lonMin, lonMax,
                isCityFilter, isMainStationFilter, countryFilter,
                out);
      }
      // Se o intervalo de pesquisa passa para o lado direito (latMax >= lat do nó)
      if (latMax >= lat) {
        rangeSearchRecursive(node.right,
                depth + 1,
                latMin, latMax, lonMin, lonMax,
                isCityFilter, isMainStationFilter, countryFilter,
                out);
      }
    } else {
      // Divisão por longitude
      if (lonMin <= lon) {
        rangeSearchRecursive(node.left,
                depth + 1,
                latMin, latMax, lonMin, lonMax,
                isCityFilter, isMainStationFilter, countryFilter,
                out);
      }
      if (lonMax >= lon) {
        rangeSearchRecursive(node.right,
                depth + 1,
                latMin, latMax, lonMin, lonMax,
                isCityFilter, isMainStationFilter, countryFilter,
                out);
      }
    }
  }

  /**
   * Aplica os filtros opcionais da USEI08 a uma estação.
   */
  private boolean matchesFilters(Station s,
                                 Boolean isCityFilter,
                                 Boolean isMainStationFilter,
                                 String countryFilter) {

    if (isCityFilter != null && s.isCity() != isCityFilter.booleanValue()) {
      return false;
    }

    if (isMainStationFilter != null && s.isMainStation() != isMainStationFilter.booleanValue()) {
      return false;
    }

    if (countryFilter != null) {
      // Comparação case-insensitive para robustez
      if (!s.getCountry().equalsIgnoreCase(countryFilter)) {
        return false;
      }
    }

    return true;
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
