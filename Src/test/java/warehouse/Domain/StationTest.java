package warehouse.Domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StationTest {


    @Test
    void testStationToString() {
        Station s = new Station("PT", "Europe/Lisbon", "WET", "Lisboa - Santa Apolónia", 38.711, -9.133, true, true, false);
        String repr = s.toString();

        assertTrue(repr.contains("Lisboa - Santa Apolónia"));
        assertTrue(repr.contains("PT"));
        assertTrue(repr.contains("WET"));
    }


    @Test
    void testStationEquals() {
        Station s1 = new Station("PT", "Europe/Lisbon", "WET", "Lisboa - Santa Apolónia", 38.711, -9.133, true, true, false);
        Station s2 = new Station("PT", "Europe/Lisbon", "WET", "Lisboa - Santa Apolónia", 38.711, -9.133, true, true, false);
        Station s3 = new Station("FR", "Europe/Paris", "CET", "Paris Gare de Lyon", 48.844, 2.374, true, true, false);

        assertEquals(s1, s2);      // Objetos iguais
        assertNotEquals(s1, s3);   // Objetos diferentes
    }


    @Test
    void testStationHashCode() {
        Station s1 = new Station("PT", "Europe/Lisbon", "WET", "Lisboa - Santa Apolónia", 38.711, -9.133, true, true, false);
        Station s2 = new Station("PT", "Europe/Lisbon", "WET", "Lisboa - Santa Apolónia", 38.711, -9.133, true, true, false);

        assertEquals(s1.hashCode(), s2.hashCode(), "hashCode deve ser igual para objetos iguais");
    }

}