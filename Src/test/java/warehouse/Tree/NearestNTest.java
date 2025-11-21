package warehouse.Tree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import warehouse.Domain.Station;
import warehouse.Domain.StationIndex;
import warehouse.util.GeoUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for USEI09 - Nearest-N (uses KDTree2D + NearestN from the repo).
 *
 * Uses StationIndex to produce the two sorted lists required by KDTree2D constructor.
 */
public class NearestNTest {

    private KDTree2D tree;
    private NearestN nearest;

    @BeforeEach
    void setUp() {
        // Build a small in-memory station index
        StationIndex index = new StationIndex();

        // Station(String country, String timeZone, String timeZoneGroup,
        //         String name, double latitude, double longitude,
        //         boolean isCity, boolean isMainStation, boolean isAirport)

        index.addStation(new Station("PT", "Europe/Lisbon", "WET",
                "Lisboa-Oriente", 38.7670, -9.0990, true, true, false));

        index.addStation(new Station("PT", "Europe/Lisbon", "WET",
                "Lisboa-SAP", 38.7139, -9.1213, true, false, false));

        index.addStation(new Station("PT", "Europe/Lisbon", "WET",
                "Porto-Campanha", 41.1500, -8.5850, true, true, false));

        index.addStation(new Station("ES", "Europe/Madrid", "CET",
                "Madrid-Atocha", 40.4066, -3.6900, true, true, false));

        index.addStation(new Station("ES", "Europe/Madrid", "CET",
                "Sevilla", 37.3891, -5.9845, true, false, false));

        // Get the two required sorted lists from StationIndex (USEI06 outputs)
        List<Station> sortedByLat = index.getStationsSortedByLatitude();
        List<Station> sortedByLon = index.getStationsSortedByLongitude();

        // Build KDTree2D using the two lists (bulk constructor present in repo)
        tree = new KDTree2D(sortedByLat, sortedByLon);

        // Create the NearestN searcher
        nearest = new NearestN(tree);
    }

    @Test
    void testNearestN_noFilters_returnsNOrderedByDistance() {
        double qLat = 38.72;   // near Lisbon
        double qLon = -9.13;
        int n = 3;

        List<Station> res = nearest.findNearestN(qLat, qLon, n, null, null, null, null);

        assertNotNull(res);
        assertEquals(n, res.size(), "Should return exactly N results");

        // verify distances are non-decreasing
        for (int i = 1; i < res.size(); i++) {
            double dPrev = GeoUtils.haversine(qLat, qLon, res.get(i-1).getLatitude(), res.get(i-1).getLongitude());
            double dCur  = GeoUtils.haversine(qLat, qLon, res.get(i).getLatitude(), res.get(i).getLongitude());
            assertTrue(dPrev <= dCur + 1e-9, "Results must be sorted by ascending distance");
        }
    }

    @Test
    void testNearestN_countryFilter_PT_only() {
        double qLat = 40.0;
        double qLon = -6.0;
        List<Station> res = nearest.findNearestN(qLat, qLon, 10, null, null, "PT", null);

        assertNotNull(res);
        assertTrue(res.size() > 0, "Should find at least one PT station");
        assertTrue(res.stream().allMatch(s -> s.getCountry().equalsIgnoreCase("PT")),
                "All returned stations must be from PT");
    }

    @Test
    void testNearestN_isMainFilter() {
        double qLat = 38.72;
        double qLon = -9.13;

        List<Station> res = nearest.findNearestN(qLat, qLon, 10, null, true, null, null);

        assertNotNull(res);
        assertTrue(res.size() > 0);
        assertTrue(res.stream().allMatch(Station::isMainStation),
                "All returned stations must be main stations when filter isMain=true");
    }

    @Test
    void testNearestN_isCityFilter() {
        double qLat = 38.72;
        double qLon = -9.13;

        // There are only city stations in our small dataset, but test that filter is applied
        List<Station> res = nearest.findNearestN(qLat, qLon, 10, true, null, null, null);

        assertNotNull(res);
        assertTrue(res.size() > 0);
        assertTrue(res.stream().allMatch(Station::isCity),
                "All returned stations must be city stations when filter isCity=true");
    }

    @Test
    void testNearestN_noResults_for_countryJP() {
        double qLat = 0.0;
        double qLon = 0.0;

        List<Station> res = nearest.findNearestN(qLat, qLon, 5, null, null, "JP", null);
        assertNotNull(res);
        assertTrue(res.isEmpty(), "No stations should match country JP in this dataset");
    }

    @Test
    void testNearestN_requestMoreThanAvailable_returnsAll() {
        double qLat = 38.72;
        double qLon = -9.13;

        List<Station> res = nearest.findNearestN(qLat, qLon, 100, null, null, null, null);
        assertNotNull(res);
        // We added 5 stations in setUp
        assertEquals(5, res.size(), "Requesting more than available should return all stations");
    }
}
