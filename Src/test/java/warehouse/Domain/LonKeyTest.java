package warehouse.Domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LonKeyTest {

    @Test
    void testLonKeyCompareTo() {
        LonKey k1 = new LonKey(-9.133, "Lisboa");
        LonKey k2 = new LonKey(-9.133, "Porto");
        LonKey k3 = new LonKey(-8.0, "Lisboa");

        // Mesmo longitude, nomes diferentes
        assertTrue(k1.compareTo(k2) < 0);

        // Longitude diferente
        assertTrue(k1.compareTo(k3) < 0);

        // Mesmo longitude e nome
        LonKey k4 = new LonKey(-9.133, "Lisboa");
        assertEquals(0, k1.compareTo(k4));
    }


    @Test
    void testLonKeyEquals() {
        LonKey k1 = new LonKey(-9.133, "Lisboa");
        LonKey k2 = new LonKey(-9.133, "Porto");
        LonKey k3 = new LonKey(-8.0, "Lisboa");
        LonKey k4 = new LonKey(-9.133, "Lisboa");

        assertEquals(k1, k4);       // Objetos iguais
        assertNotEquals(k1, k2);    // Mesma longitude, nomes diferentes
        assertNotEquals(k1, k3);    // Longitude diferente
    }


    @Test
    void testLonKeyHashCode() {
        LonKey k1 = new LonKey(-9.133, "Lisboa");
        LonKey k4 = new LonKey(-9.133, "Lisboa");

        assertEquals(k1.hashCode(), k4.hashCode(), "hashCode deve ser igual para objetos iguais");
    }

}