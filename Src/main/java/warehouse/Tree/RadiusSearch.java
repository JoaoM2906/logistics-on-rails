package warehouse.Tree;

import warehouse.Domain.DistanceKey;
import warehouse.Domain.Point2D;
import warehouse.Domain.EuropeanStation;
import warehouse.util.GeoUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * USEI10 – Radius search & density summary.
 *
 * Dado um ponto (lat, lon) e um raio R (km), percorre a KD-Tree 2D e:
 *  - encontra todas as estações dentro de R km;
 *  - guarda-as numa AVLTree ordenada por (distância ASC, nome DESC);
 *  - calcula um resumo de densidade por país e por isCity.
 */
public class RadiusSearch {

    private final KDTree2D tree;

    public RadiusSearch(KDTree2D tree) {
        this.tree = tree;
    }

    public Result searchWithinRadius(double targetLat,
                                     double targetLon,
                                     double radiusKm) {

        Result result = new Result();

        if (tree.root() == null || radiusKm < 0) {
            return result;
        }

        Point2D target = new Point2D(targetLat, targetLon);
        searchRecursive(tree.root(), target, radiusKm, 0, result);
        return result;
    }

    /**
     * Pesquisa recursiva na KD-tree com pruning:
     *  - visita sempre o ramo "mais perto" relativamente ao ponto alvo;
     *  - só visita o ramo "mais longe" se a distância mínima à linha de divisão
     *    for <= raio.
     */
    private void searchRecursive(KDNode node,
                                 Point2D target,
                                 double radiusKm,
                                 int depth,
                                 Result result) {

        if (node == null) return;

        double tLat = target.latitude();
        double tLon = target.longitude();
        double nLat = node.point.latitude();
        double nLon = node.point.longitude();

        // 1) processar o bucket deste nó
        List<EuropeanStation> bucketEuropeanStations = node.getStations();
        for (EuropeanStation s : bucketEuropeanStations) {
            double dist = GeoUtils.haversine(
                    tLat, tLon,
                    s.getLatitude(), s.getLongitude()
            );
            if (dist <= radiusKm) {
                result.addStationWithDistance(s, dist);
            }
        }

        // 2) decidir que lado visitar primeiro e se vale a pena visitar o outro
        boolean splitByLatitude = (depth % 2 == 0);

        KDNode near;
        KDNode far;
        double distanceToSplitLineKm;

        if (splitByLatitude) {
            // Divisão por latitude
            if (tLat < nLat) {
                near = node.left;
                far = node.right;
            } else {
                near = node.right;
                far = node.left;
            }
            distanceToSplitLineKm =
                    GeoUtils.distanceToLatitudeLineKm(tLat, tLon, nLat);
        } else {
            // Divisão por longitude
            if (tLon < nLon) {
                near = node.left;
                far = node.right;
            } else {
                near = node.right;
                far = node.left;
            }
            distanceToSplitLineKm =
                    GeoUtils.distanceToLongitudeLineKm(tLat, tLon, nLon);
        }

        // Visita sempre o ramo mais perto
        searchRecursive(near, target, radiusKm, depth + 1, result);

        // Só visita o ramo mais longe se a "banda" da linha ainda intersectar o círculo de raio R
        if (distanceToSplitLineKm <= radiusKm) {
            searchRecursive(far, target, radiusKm, depth + 1, result);
        }
    }

    /**
     *  - AVLTree<DistanceKey, Station> com as estações ordenadas;
     *  - mapa de estatísticas por país.
     */
    public static class Result {

        private final AVLTree<DistanceKey, EuropeanStation> stationsByDistance;
        private final Map<String, CountryStats> statsByCountry;

        public Result() {
            this.stationsByDistance = new AVLTree<>();
            this.statsByCountry = new HashMap<>();
        }

        /**
         * Adiciona uma estação encontrada ao resultado:
         *  - insere na AVLTree com chave (distância, nome);
         *  - atualiza contagens de densidade por país e isCity.
         */
        void addStationWithDistance(EuropeanStation europeanStation, double distanceKm) {
            DistanceKey key = new DistanceKey(distanceKm, europeanStation.getName());
            stationsByDistance.insert(key, europeanStation);

            String country = europeanStation.getCountry();
            CountryStats stats =
                    statsByCountry.computeIfAbsent(country, c -> new CountryStats());
            stats.increment(europeanStation.isCity());
        }

        /**
         * AVLTree ordenada por (distância ASC, nome DESC).
         */
        public AVLTree<DistanceKey, EuropeanStation> getStationsTree() {
            return stationsByDistance;
        }

        /**
         * Mapa country -> estatísticas de densidade (total, cidades, não-cidades).
         */
        public Map<String, CountryStats> getStatsByCountry() {
            return statsByCountry;
        }
    }

    /**
     * Estatísticas de densidade para um país:
     *  - total de estações;
     *  - número de estações cidade (isCity = true);
     *  - número de estações não-cidade (isCity = false).
     */
    public static class CountryStats {
        private int total;
        private int cityCount;
        private int nonCityCount;

        void increment(boolean isCity) {
            total++;
            if (isCity) cityCount++;
            else nonCityCount++;
        }

        public int getTotal() {
            return total;
        }

        public int getCityCount() {
            return cityCount;
        }

        public int getNonCityCount() {
            return nonCityCount;
        }
    }
}
