package warehouse.Tree;

import warehouse.Domain.EuropeanStation;
import warehouse.Domain.Point2D;
import warehouse.util.GeoUtils;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * USEI09 – Nearest-N search with optional filters.
 * Filters supported:
 *  - is_city (Boolean)
 *  - is_main_station (Boolean)
 *  - country (String: "PT", "ES", "ALL")
 *  - timezone (String, optional)
 */
public class NearestN {

    private final KDTree2D tree;

    public NearestN(KDTree2D tree) {
        this.tree = tree;
    }

    public List<EuropeanStation> findNearestN(
            double targetLat,
            double targetLon,
            int n,
            Boolean isCityFilter,
            Boolean isMainFilter,
            String countryFilter,
            String timezoneFilter) {

        if (tree.root() == null || n <= 0) {
            return List.of();
        }

        PriorityQueue<StationDistance> heap = new PriorityQueue<>(
                Comparator.comparingDouble(sd -> -sd.distance) // max-heap
        );

        Point2D target = new Point2D(targetLat, targetLon);

        search(tree.root(), target, n, heap,
                isCityFilter, isMainFilter, countryFilter, timezoneFilter, 0);

        // devolver ordenado por distância crescente
        return heap.stream()
                .sorted(Comparator.comparingDouble(sd -> sd.distance))
                .map(sd -> sd.europeanStation)
                .toList();
    }

    private static class StationDistance {
        final EuropeanStation europeanStation;
        final double distance;
        StationDistance(EuropeanStation s, double d) {
            europeanStation = s; distance = d;
        }
    }

    private void search(KDNode node, Point2D target, int n,
                        PriorityQueue<StationDistance> heap,
                        Boolean isCityFilter,
                        Boolean isMainFilter,
                        String countryFilter,
                        String timezoneFilter,
                        int depth) {

        if (node == null) return;

        boolean splitByLat = (depth % 2 == 0);

        double nodeCoord = splitByLat ? node.point.latitude() : node.point.longitude();
        double targetCoord = splitByLat ? target.latitude() : target.longitude();

        // 1 — bucket
        for (EuropeanStation st : node.getStations()) {

            if (!passesFilters(st, isCityFilter, isMainFilter, countryFilter, timezoneFilter)) {
                continue;
            }

            double dist = GeoUtils.haversine(
                    target.latitude(), target.longitude(),
                    st.getLatitude(), st.getLongitude()
            );

            heap.add(new StationDistance(st, dist));
            if (heap.size() > n) heap.poll();
        }

        // 2 — Navigate tree
        KDNode first = (targetCoord < nodeCoord) ? node.left : node.right;
        KDNode second = (first == node.left) ? node.right : node.left;

        search(first, target, n, heap,
                isCityFilter, isMainFilter, countryFilter, timezoneFilter, depth + 1);

        // pruning
        double bestDist = heap.isEmpty() ? Double.MAX_VALUE : heap.peek().distance;
        double axisDist = Math.abs(targetCoord - nodeCoord) * 111.0;

        if (axisDist < bestDist || heap.size() < n) {
            search(second, target, n, heap,
                    isCityFilter, isMainFilter, countryFilter, timezoneFilter, depth + 1);
        }
    }

    private boolean passesFilters(EuropeanStation s,
                                  Boolean isCity,
                                  Boolean isMain,
                                  String country,
                                  String timezone) {

        if (isCity != null && s.isCity() != isCity) return false;
        if (isMain != null && s.isMainStation() != isMain) return false;

        if (country != null && !country.equalsIgnoreCase("ALL")) {
            if (!s.getCountry().equalsIgnoreCase(country)) return false;
        }

        if (timezone != null && !timezone.isEmpty()) {
            if (!s.getTimeZone().equalsIgnoreCase(timezone)) return false;
        }

        return true;
    }
}
