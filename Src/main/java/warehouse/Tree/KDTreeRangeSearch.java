package warehouse.Tree;

import warehouse.Domain.Station;
import warehouse.Domain.Point2D;

import java.util.ArrayList;
import java.util.List;


public class KDTreeRangeSearch {

    private final KDTree2D tree;

    /**
     * Cria um serviço de pesquisa USEI08 a partir de uma KD-Tree já construída (USEI07).
     *
     * @param tree KD-Tree 2D balanceada com as estações.
     */
    public KDTreeRangeSearch(KDTree2D tree) {
        if (tree == null) {
            throw new IllegalArgumentException("KDTree2D não pode ser null");
        }
        this.tree = tree;
    }

    // ============================================================
    //  API PÚBLICA USEI08
    // ============================================================

    /**
     * Pesquisa todas as estações dentro de um retângulo geográfico:
     * lat ∈ [latMin, latMax], lon ∈ [lonMin, lonMax], sem filtros adicionais.
     *
     * @param latMin latitude mínima (inclusive)
     * @param latMax latitude máxima (inclusive)
     * @param lonMin longitude mínima (inclusive)
     * @param lonMax longitude máxima (inclusive)
     * @return lista de estações dentro da área
     */
    public List<Station> searchByArea(double latMin,
                                      double latMax,
                                      double lonMin,
                                      double lonMax) {
        return searchByArea(latMin, latMax, lonMin, lonMax, null, null, null);
    }


    public List<Station> searchByArea(double latMin,
                                      double latMax,
                                      double lonMin,
                                      double lonMax,
                                      Boolean isCityFilter,
                                      Boolean isMainStationFilter,
                                      String countryFilter) {

        List<Station> result = new ArrayList<>();

        KDNode root = tree.root();
        if (root == null) {
            return result;
        }

        // Garantir que min <= max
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

        // Normalizar countryFilter: "ALL" ou vazio => sem filtro
        String normalizedCountry = null;
        if (countryFilter != null) {
            String trimmed = countryFilter.trim();
            if (!trimmed.isEmpty() && !trimmed.equalsIgnoreCase("ALL")) {
                normalizedCountry = trimmed;
            }
        }

        // Range search recursivo com pruning típico de KD-Tree
        rangeSearchRecursive(root,
                0,
                latMin, latMax,
                lonMin, lonMax,
                isCityFilter,
                isMainStationFilter,
                normalizedCountry,
                result);

        return result;
    }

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
        Point2D p = node.point;
        double lat = p.latitude();
        double lon = p.longitude();

        // 1) Se o ponto do nó está dentro da área, verificar filtros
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
            if (latMin <= lat) {
                rangeSearchRecursive(node.left,
                        depth + 1,
                        latMin, latMax, lonMin, lonMax,
                        isCityFilter, isMainStationFilter, countryFilter,
                        out);
            }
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
     * Aplica os filtros opcionais de USEI08 a uma estação concreta.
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
            // Comparação case-insensitive
            if (!s.getCountry().equalsIgnoreCase(countryFilter)) {
                return false;
            }
        }

        return true;
    }
}
