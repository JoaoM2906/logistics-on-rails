package warehouse.Domain;

import java.util.Objects;

/**
 * Composite key used to index stations by time zone group, country and name.
 * <p>
 * Ordering rules:
 * <ol>
 *     <li>First by {@code timeZoneGroup} (ascending);</li>
 *     <li>On ties, by {@code country} (ascending);</li>
 *     <li>On ties, by {@code stationName} (lexicographically, case-sensitive).</li>
 * </ol>
 */
public class TimeZoneKey implements Comparable<TimeZoneKey> {

    private final String timeZoneGroup;
    private final String country;
    private final String stationName;

    /**
     * Creates a new time zone key.
     *
     * @param timeZoneGroup time zone group (e.g., "Europe/Lisbon")
     * @param country       country code or name used as secondary sort key
     * @param stationName   station name used as tiebreaker
     */
    public TimeZoneKey(String timeZoneGroup, String country, String stationName) {
        if (timeZoneGroup == null || country == null || stationName == null) {
            throw new NullPointerException("TimeZoneKey fields cannot be null");
        }

        this.timeZoneGroup = timeZoneGroup;
        this.country = country;
        this.stationName = stationName;
    }

    @Override
    public int compareTo(TimeZoneKey o) {
        // 1. Time zone group
        int cmp = this.timeZoneGroup.compareTo(o.timeZoneGroup);
        if (cmp != 0) return cmp;

        // 2. Country
        cmp = this.country.compareTo(o.country);
        if (cmp != 0) return cmp;

        // 3. Station name
        return this.stationName.compareTo(o.stationName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeZoneKey)) return false;
        TimeZoneKey that = (TimeZoneKey) o;
        return Objects.equals(timeZoneGroup, that.timeZoneGroup) &&
                Objects.equals(country, that.country) &&
                Objects.equals(stationName, that.stationName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timeZoneGroup, country, stationName);
    }
}
