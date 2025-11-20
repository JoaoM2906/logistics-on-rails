package warehouse.Domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeZoneKeyTest {

    @Test
    void testTimeZoneKeyCompareTo() {
        TimeZoneKey t1 = new TimeZoneKey("CET", "FR", "Paris");
        TimeZoneKey t2 = new TimeZoneKey("CET", "FR", "Lyon");
        TimeZoneKey t3 = new TimeZoneKey("CET", "DE", "Berlin");
        TimeZoneKey t4 = new TimeZoneKey("WET", "PT", "Lisboa");

        // Mesmo TZ, mesmo país, nomes diferentes
        assertTrue(t1.compareTo(t2) > 0);

        // Mesmo TZ, países diferentes
        assertTrue(t1.compareTo(t3) > 0);

        // TZ diferente
        assertTrue(t1.compareTo(t4) < 0);

        // Objetos iguais
        TimeZoneKey t5 = new TimeZoneKey("CET", "FR", "Paris");
        assertEquals(0, t1.compareTo(t5));
    }


    @Test
    void testTimeZoneKeyEquals() {
        TimeZoneKey t1 = new TimeZoneKey("CET", "FR", "Paris");
        TimeZoneKey t2 = new TimeZoneKey("CET", "FR", "Lyon");
        TimeZoneKey t3 = new TimeZoneKey("CET", "DE", "Berlin");
        TimeZoneKey t4 = new TimeZoneKey("CET", "FR", "Paris");

        assertEquals(t1, t4);      // Objetos iguais
        assertNotEquals(t1, t2);   // Mesma TZ e país, nomes diferentes
        assertNotEquals(t1, t3);   // TZ e país diferentes
    }


    @Test
    void testTimeZoneKeyHashCode() {
        TimeZoneKey t1 = new TimeZoneKey("CET", "FR", "Paris");
        TimeZoneKey t4 = new TimeZoneKey("CET", "FR", "Paris");

        assertEquals(t1.hashCode(), t4.hashCode(), "hashCode deve ser igual para objetos iguais");
    }

}