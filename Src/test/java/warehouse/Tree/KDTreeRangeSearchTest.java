package warehouse.Tree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import warehouse.Domain.Station;
import warehouse.Domain.StationIndex;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KDTreeRangeSearchTest {

    private KDTreeRangeSearch rangeSearch;

    private Station ptSantaCombaDao;
    private Station ptFaro;
    private Station esMalaga;
    private Station esValladolid;
    private Station frChateauArnoux;

    @BeforeEach
    void setUp() {

        List<Station> stations = new ArrayList<>();

        ptSantaCombaDao = new Station(
                "PT", "('Europe/Lisbon',)", "WET/GMT",
                "Santa Comba Dao", 40.397450, -8.129727,
                true, false, false
        );

        ptFaro = new Station(
                "PT", "('Europe/Lisbon',)", "WET/GMT",
                "Faro", 37.019187, -7.940261,
                true, false, false
        );

        esMalaga = new Station(
                "ES", "('Europe/Madrid',)", "CET",
                "Malaga-Maria Zambrano", 36.711819, -4.432140,
                false, true, false
        );

        esValladolid = new Station(
                "ES", "('Europe/Madrid',)", "CET",
                "Valladolid Campo Grande", 41.641971, -4.727004,
                false, true, false
        );

        frChateauArnoux = new Station(
                "FR", "('Europe/Paris',)", "CET",
                "Chateau-Arnoux-St-Auban", 44.081790, 6.001625,
                true, false, false
        );

        stations.add(ptSantaCombaDao);
        stations.add(ptFaro);
        stations.add(esMalaga);
        stations.add(esValladolid);
        stations.add(frChateauArnoux);

        StationIndex index = new StationIndex();
        for (Station s : stations)
            index.addStation(s);

        KDTree2D tree = new KDTree2D(
                index.getStationsSortedByLatitude(),
                index.getStationsSortedByLongitude()
        );

        rangeSearch = new KDTreeRangeSearch(tree);
    }

    @Test
    void testWithoutFilters_returnsAllStationsInRectangle() {
        List<Station> result = rangeSearch.searchByArea(
                36.0, 42.0, -10.0, -4.0
        );

        assertEquals(4, result.size());
        assertTrue(result.contains(ptSantaCombaDao));
        assertTrue(result.contains(ptFaro));
        assertTrue(result.contains(esMalaga));
        assertTrue(result.contains(esValladolid));
        assertFalse(result.contains(frChateauArnoux));
    }

    @Test
    void testCityFilterOnly_returnsOnlyCities() {
        List<Station> result = rangeSearch.searchByArea(
                36.0, 42.0, -10.0, -4.0,
                true, null, null
        );

        assertEquals(2, result.size());
        assertTrue(result.contains(ptSantaCombaDao));
        assertTrue(result.contains(ptFaro));
        assertFalse(result.contains(esMalaga));
        assertFalse(result.contains(esValladolid));
    }

    @Test
    void testMainStationAndCountryFilter_ES_only() {
        List<Station> result = rangeSearch.searchByArea(
                36.0, 42.0, -10.0, -4.0,
                null, true, "ES"
        );

        assertEquals(2, result.size());
        assertTrue(result.contains(esMalaga));
        assertTrue(result.contains(esValladolid));
        assertFalse(result.contains(ptFaro));
    }

    @Test
    void testConflictingFilters_returnsEmpty() {
        List<Station> result = rangeSearch.searchByArea(
                36.0, 42.0, -10.0, -4.0,
                true, true, "PT"
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void testCountryAll_isIgnored() {
        List<Station> result = rangeSearch.searchByArea(
                36.0, 42.0, -10.0, -4.0,
                true, null, "ALL"
        );

        assertEquals(2, result.size());
        assertTrue(result.contains(ptSantaCombaDao));
        assertTrue(result.contains(ptFaro));
    }

    @Test
    void testBoundaryCoordinatesIncluded() {
        List<Station> result = rangeSearch.searchByArea(
                37.019187, 40.397450,
                -8.129727, -7.940261
        );

        assertTrue(result.contains(ptFaro));
        assertTrue(result.contains(ptSantaCombaDao));
        assertEquals(2, result.size());
    }


    @Test
    void testEmptyAreaNoStations() {
        List<Station> result = rangeSearch.searchByArea(
                0.0, 1.0,
                0.0, 1.0
        );

        assertTrue(result.isEmpty());
    }


    @Test
    void testSwappedBoundsAreHandled() {
        List<Station> result = rangeSearch.searchByArea(
                42.0, 36.0,   // invertido
                -4.0, -10.0   // invertido
        );


        assertEquals(4, result.size());
    }


    @Test
    void testCountryFilter_PT_only() {
        List<Station> result = rangeSearch.searchByArea(
                36.0, 42.0, -10.0, -4.0,
                null, null, "PT"
        );

        assertEquals(2, result.size());
        assertTrue(result.contains(ptSantaCombaDao));
        assertTrue(result.contains(ptFaro));
    }


    @Test
    void testCountryFilter_ES_only() {
        List<Station> result = rangeSearch.searchByArea(
                36.0, 42.0, -10.0, -4.0,
                null, null, "ES"
        );

        assertEquals(2, result.size());
        assertTrue(result.contains(esMalaga));
        assertTrue(result.contains(esValladolid));
    }

    /** Filtro por city=false (estações que não são cidade). */
    @Test
    void testCityFalseFilter() {
        List<Station> result = rangeSearch.searchByArea(
                36.0, 42.0, -10.0, -4.0,
                false, null, null
        );

        assertEquals(2, result.size());
        assertTrue(result.contains(esMalaga));
        assertTrue(result.contains(esValladolid));
    }
}
