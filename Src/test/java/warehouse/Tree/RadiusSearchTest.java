package warehouse.Tree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import warehouse.Domain.EuropeanStation;
import warehouse.Domain.StationIndex;
import warehouse.Tree.RadiusSearch.CountryStats;
import warehouse.Tree.RadiusSearch.Result;
import warehouse.util.GeoUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RadiusSearchTest {

    private KDTree2D tree;
    private RadiusSearch radiusSearch;

    @BeforeEach
    void setUp() {
        StationIndex index = new StationIndex();

        index.addStation(new EuropeanStation(
                "PT", "('Europe/Lisbon',)", "WET/GMT",
                "Lisboa Santa Apolonia",
                38.71387, -9.122271,
                false, true, false));

        index.addStation(new EuropeanStation(
                "PT", "('Europe/Lisbon',)", "WET/GMT",
                "Lisboa",
                38.71387, -9.122271,
                true, false, false));

        index.addStation(new EuropeanStation(
                "PT", "('Europe/Lisbon',)", "WET/GMT",
                "Lisboa Oriente",
                38.71387, -9.122271,
                false, false, false));

        index.addStation(new EuropeanStation(
                "PT", "('Europe/Lisbon',)", "WET/GMT",
                "Venda Nova",
                38.7553352, -9.22026,
                true, false, false));

        index.addStation(new EuropeanStation(
                "PT", "('Europe/Lisbon',)", "WET/GMT",
                "Aeroporto de Lisboa Humberto Delgado",
                38.7693277, -9.128510400000035,
                false, false, true));

        index.addStation(new EuropeanStation(
                "PT", "('Europe/Lisbon',)", "WET/GMT",
                "Almada",
                38.6765238, -9.1651047,
                true, false, false));

        // Listas ordenadas por latitude e longitude (USEI06)
        List<EuropeanStation> sortedByLat = index.getStationsSortedByLatitude();
        List<EuropeanStation> sortedByLon = index.getStationsSortedByLongitude();

        // KD-tree balanceada (USEI07)
        tree = new KDTree2D(sortedByLat, sortedByLon);

        // Serviço de raio (USEI10)
        radiusSearch = new RadiusSearch(tree);
    }

    @Test
    void testSearchWithinRadius_ordersByDistanceAscAndNameDesc() {
        // Mesmo target do teu teste na TreeMain (screenshot)
        double qLat = 38.7223;
        double qLon = -9.1393;
        double radiusKm = 10.0;

        Result result = radiusSearch.searchWithinRadius(qLat, qLon, radiusKm);

        List<EuropeanStation> orderedEuropeanStations =
                result.getStationsTree().inOrderTraversal();

        // Devem ser as 6 estações à volta de Lisboa
        assertEquals(6, orderedEuropeanStations.size());

        // 1) Distâncias não decrescentes (ordem ASC por distância)
        double prevDist = -1.0;
        for (EuropeanStation s : orderedEuropeanStations) {
            double d = GeoUtils.haversine(
                    qLat, qLon,
                    s.getLatitude(), s.getLongitude());

            assertTrue(d <= radiusKm + 1e-6,
                    "Todas as estações na árvore têm de estar dentro do raio");

            if (prevDist >= 0) {
                assertTrue(d + 1e-6 >= prevDist,
                        "Distâncias devem estar em ordem não decrescente");
            }
            prevDist = d;
        }

        // 2) As três primeiras têm as MESMAS coords → tie por distância
        //    A ordenação tem de ser por nome DESC
        assertEquals("Lisboa Santa Apolonia", orderedEuropeanStations.get(0).getName());
        assertEquals("Lisboa Oriente",        orderedEuropeanStations.get(1).getName());
        assertEquals("Lisboa",                orderedEuropeanStations.get(2).getName());
    }

    @Test
    void testSearchWithinRadius_densitySummaryByCountry() {
        double qLat = 38.7223;
        double qLon = -9.1393;
        double radiusKm = 10.0;

        Result result = radiusSearch.searchWithinRadius(qLat, qLon, radiusKm);

        Map<String, CountryStats> statsByCountry = result.getStatsByCountry();

        assertEquals(1, statsByCountry.size());
        assertTrue(statsByCountry.containsKey("PT"));

        CountryStats pt = statsByCountry.get("PT");
        assertNotNull(pt);

        assertEquals(6, pt.getTotal());
        assertEquals(3, pt.getCityCount());
        assertEquals(3, pt.getNonCityCount());
    }

    @Test
    void testSearchWithinRadius_smallRadiusReturnsEmpty() {
        // Ponto longe de tudo / raio muito pequeno
        double qLat = 0.0;
        double qLon = 0.0;
        double radiusKm = 1.0;

        Result result = radiusSearch.searchWithinRadius(qLat, qLon, radiusKm);

        assertTrue(result.getStationsTree().inOrderTraversal().isEmpty());
        assertTrue(result.getStatsByCountry().isEmpty());
    }

    @Test
    void testSearchWithinRadius_negativeRadiusReturnsEmpty() {
        double qLat = 38.7223;
        double qLon = -9.1393;

        Result result = radiusSearch.searchWithinRadius(qLat, qLon, -5.0);

        assertTrue(result.getStationsTree().inOrderTraversal().isEmpty());
        assertTrue(result.getStatsByCountry().isEmpty());
    }
}
