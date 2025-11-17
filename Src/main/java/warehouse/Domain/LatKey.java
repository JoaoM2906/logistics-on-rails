package warehouse.Domain;

import java.util.Objects;

/**
 * Composite key used to index stations by latitude and name.
 * <p>
 * Ordering rules:
 * <ol>
 *     <li>First by {@code latitude} (ascending);</li>
 *     <li>On ties, by {@code stationName} (lexicographically, case-sensitive).</li>
 * </ol>
 */
public class LatKey implements Comparable<LatKey> {

    private final double latitude;
    private final String stationName;

    /**
     * Creates a new latitude key.
     *
     * @param latitude    latitude value
     * @param stationName station name used as a tiebreaker (may be empty but not required)
     */
    public LatKey(double latitude, String stationName) {
        this.latitude = latitude;
        this.stationName = stationName;
    }

    @Override
    public int compareTo(LatKey o) {
        // First compare by latitude
        int cmp = Double.compare(this.latitude, o.latitude);
        if (cmp != 0) return cmp;

        // Then compare by station name to guarantee a total order
        return this.stationName.compareTo(o.stationName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LatKey)) return false;
        LatKey latKey = (LatKey) o;
        return Double.compare(latKey.latitude, latitude) == 0 &&
                Objects.equals(stationName, latKey.stationName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, stationName);
    }
}
