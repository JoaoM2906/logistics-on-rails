package warehouse.Domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EuropeanStationIndexTest {

    private StationIndex index;
    private EuropeanStation lisbon;
    private EuropeanStation paris;
    private EuropeanStation madrid;

    @BeforeEach
    void setUp() {
        index = new StationIndex();

        lisbon = new EuropeanStation("PT","Europe/Lisbon","WET","Lisboa - Santa Apolónia",38.711,-9.133,true,true,false);
        paris = new EuropeanStation("FR","Europe/Paris","CET","Paris Gare de Lyon",48.844,2.374,true,true,false);
        madrid = new EuropeanStation("ES","Europe/Madrid","CET","Madrid-Barajas Airport",40.493,-3.566,false,false,true);

        index.addStation(lisbon);
        index.addStation(paris);
        index.addStation(madrid);
    }


    @Test
    void testAddStation() {
        StationIndex index = new StationIndex();
        EuropeanStation s = new EuropeanStation("PT","Europe/Lisbon","WET","Lisboa",38.711,-9.133,true,true,false);
        index.addStation(s);

        // Verifica que foi inserida nas árvores de latitude, longitude e time zone
        List<EuropeanStation> latResults = index.getStationsByLatitudeRange(38.0, 39.0);
        assertTrue(latResults.contains(s));

        List<EuropeanStation> lonResults = index.getStationsByLongitudeRange(-10.0, -9.0);
        assertTrue(lonResults.contains(s));

        List<EuropeanStation> tzResults = index.getStationsByTimeZone("WET");
        assertTrue(tzResults.contains(s));
    }

    @Test
    void testGetStationsByTimeZoneExisting() {
        List<EuropeanStation> results = index.getStationsByTimeZone("CET");
        assertEquals(2, results.size());
        assertEquals("ES", results.get(0).getCountry());
        assertEquals("FR", results.get(1).getCountry());
    }

    @Test
    void testGetStationsByTimeZoneNonExisting() {
        List<EuropeanStation> results = index.getStationsByTimeZone("GMT+5");
        assertTrue(results.isEmpty());
    }


    @Test
    void testGetStationsByTimeZoneNull() {
        assertThrows(NullPointerException.class, () ->
                index.getStationsByTimeZone(null)
        );
    }


    @Test
    void testGetStationsByTimeZoneEmptyString() {
        assertTrue(index.getStationsByTimeZone("").isEmpty());
    }


    @Test
    void testGetStationsByTimeZoneRange() {
        List<EuropeanStation> results = index.getStationsByTimeZoneRange("CET","WET");
        assertEquals(3, results.size());
    }
    @Test
    void testGetStationsByTimeZoneRangeInverted() {
        assertThrows(IllegalArgumentException.class, () ->
                index.getStationsByTimeZoneRange("WET", "CET")
        );
    }


    @Test
    void testGetStationsByLatitudeRangeNormal() {
        List<EuropeanStation> results = index.getStationsByLatitudeRange(38.0,41.0);
        assertEquals(2, results.size());
        assertTrue(results.contains(lisbon));
        assertTrue(results.contains(madrid));
    }

    @Test
    void testGetStationsByLatitudeRangeEmpty() {
        List<EuropeanStation> results = index.getStationsByLatitudeRange(50.0, 60.0);
        assertTrue(results.isEmpty());
    }

    @Test
    void testGetStationsByLatitudeRangeInverted() {
        assertThrows(IllegalArgumentException.class, () ->
                index.getStationsByLatitudeRange(50.0, 20.0)
        );
    }


    @Test
    void testGetStationsByLongitudeRangeNormal() {
        List<EuropeanStation> results = index.getStationsByLongitudeRange(-10.0, 0.0);
        assertEquals(2, results.size());
        assertTrue(results.contains(lisbon));
        assertTrue(results.contains(madrid));
    }

    @Test
    void testGetStationsByLongitudeRangeEmpty() {
        List<EuropeanStation> results = index.getStationsByLongitudeRange(10.0, 20.0);
        assertTrue(results.isEmpty());
    }

    @Test
    void testGetStationsByLongitudeRangeInverted() {
        assertThrows(IllegalArgumentException.class, () ->
                index.getStationsByLongitudeRange(5.0, -20.0)
        );
    }


    @Test
    void testGetStationsSortedByLatitude() {
        List<EuropeanStation> sorted = index.getStationsSortedByLatitude();
        assertEquals(3, sorted.size());
        assertEquals("Lisboa - Santa Apolónia", sorted.get(0).getName());
        assertEquals("Madrid-Barajas Airport", sorted.get(1).getName());
        assertEquals("Paris Gare de Lyon", sorted.get(2).getName());
    }

    @Test
    void testGetStationsSortedByLongitude() {
        List<EuropeanStation> sorted = index.getStationsSortedByLongitude();
        assertEquals(3, sorted.size());
        assertEquals("Lisboa - Santa Apolónia", sorted.get(0).getName());
        assertEquals("Madrid-Barajas Airport", sorted.get(1).getName());
        assertEquals("Paris Gare de Lyon", sorted.get(2).getName());
    }
}