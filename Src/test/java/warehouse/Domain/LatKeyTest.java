package warehouse.Domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LatKeyTest {

    @Test
    void testLatKeyCompareTo() {
        LatKey k1 = new LatKey(38.711, "A");
        LatKey k2 = new LatKey(38.711, "B");
        LatKey k3 = new LatKey(38.712, "A");

        // mesma latitude, nomes diferentes
        assertTrue(k1.compareTo(k2) < 0);

        // latitude diferente
        assertTrue(k1.compareTo(k3) < 0);

        // mesma latitude e nome
        assertEquals(0, k1.compareTo(new LatKey(38.711, "A")));
    }


    @Test
    void testLatKeyEquals() {
        LatKey k1 = new LatKey(38.711, "A");
        LatKey k2 = new LatKey(38.711, "B");
        LatKey k3 = new LatKey(38.712, "A");
        LatKey k4 = new LatKey(38.711, "A");

        assertEquals(k1, k4);       // mesma latitude e nome
        assertNotEquals(k1, k2);    // nomes diferentes
        assertNotEquals(k1, k3);    // latitude diferente
    }


    @Test
    void testLatKeyHashCode() {
        LatKey k1 = new LatKey(38.711, "A");
        LatKey k4 = new LatKey(38.711, "A");

        assertEquals(k1.hashCode(), k4.hashCode()); // igual porque equals é true
    }

}