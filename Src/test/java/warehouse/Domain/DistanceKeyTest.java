package warehouse.Domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DistanceKeyTest {

    @Test
    void testCompareTo_ordersByDistanceAscThenNameDesc() {
        DistanceKey dNearA = new DistanceKey(1.0, "A");
        DistanceKey dNearB = new DistanceKey(1.0, "B");
        DistanceKey dFarZ  = new DistanceKey(2.0, "Z");

        // Menor distância vem primeiro
        assertTrue(dNearA.compareTo(dFarZ) < 0);
        assertTrue(dFarZ.compareTo(dNearA) > 0);

        // Mesma distância → nome em ordem DESC
        // "B" deve vir antes de "A"
        assertTrue(dNearB.compareTo(dNearA) < 0);
        assertTrue(dNearA.compareTo(dNearB) > 0);
    }

    @Test
    void testEqualsAndHashCode() {
        DistanceKey k1 = new DistanceKey(1.234, "Lisboa");
        DistanceKey k2 = new DistanceKey(1.234, "Lisboa");
        DistanceKey k3 = new DistanceKey(1.234, "Porto");

        assertEquals(k1, k2);
        assertEquals(k1.hashCode(), k2.hashCode());

        assertNotEquals(k1, k3);
    }
}
