package warehouse.Domain;

import java.util.Objects;

/**
 * Composite key used to index stations by longitude and name.
 * <p>
 * Ordering rules:
 * <ol>
 *     <li>First by {@code longitude} (ascending);</li>
 *     <li>On ties, by {@code stationName} (lexicographically, case-sensitive).</li>
 * </ol>
 */
public class LonKey implements Comparable<LonKey> {

    private final double longitude;
    private final String stationName;

    /**
     * Creates a new longitude key.
     *
     * @param longitude   longitude value
     * @param stationName station name used as a tiebreaker
     */
    public LonKey(double longitude, String stationName) {
        this.longitude = longitude;
        this.stationName = stationName;
    }

    @Override
    public int compareTo(LonKey o) {
        // First compare by longitude
        int cmp = Double.compare(this.longitude, o.longitude);
        if (cmp != 0) return cmp;

        // Then compare by station name to guarantee a total order
        return this.stationName.compareTo(o.stationName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LonKey)) return false;
        LonKey lonKey = (LonKey) o;
        return Double.compare(lonKey.longitude, longitude) == 0 &&
                Objects.equals(stationName, lonKey.stationName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(longitude, stationName);
    }
}
