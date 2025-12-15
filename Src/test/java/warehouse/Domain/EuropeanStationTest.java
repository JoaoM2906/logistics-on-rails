package warehouse.Domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EuropeanStationTest {


    @Test
    void testStationToString() {
        EuropeanStation s = new EuropeanStation("PT", "Europe/Lisbon", "WET", "Lisboa - Santa Apolónia", 38.711, -9.133, true, true, false);
        String repr = s.toString();

        assertTrue(repr.contains("Lisboa - Santa Apolónia"));
        assertTrue(repr.contains("PT"));
        assertTrue(repr.contains("WET"));
    }


    @Test
    void testStationEquals() {
        EuropeanStation s1 = new EuropeanStation("PT", "Europe/Lisbon", "WET", "Lisboa - Santa Apolónia", 38.711, -9.133, true, true, false);
        EuropeanStation s2 = new EuropeanStation("PT", "Europe/Lisbon", "WET", "Lisboa - Santa Apolónia", 38.711, -9.133, true, true, false);
        EuropeanStation s3 = new EuropeanStation("FR", "Europe/Paris", "CET", "Paris Gare de Lyon", 48.844, 2.374, true, true, false);

        assertEquals(s1, s2);      // Objetos iguais
        assertNotEquals(s1, s3);   // Objetos diferentes
    }


    @Test
    void testStationHashCode() {
        EuropeanStation s1 = new EuropeanStation("PT", "Europe/Lisbon", "WET", "Lisboa - Santa Apolónia", 38.711, -9.133, true, true, false);
        EuropeanStation s2 = new EuropeanStation("PT", "Europe/Lisbon", "WET", "Lisboa - Santa Apolónia", 38.711, -9.133, true, true, false);

        assertEquals(s1.hashCode(), s2.hashCode(), "hashCode deve ser igual para objetos iguais");
    }

}