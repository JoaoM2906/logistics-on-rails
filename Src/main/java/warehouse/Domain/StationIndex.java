package warehouse.Domain;


import warehouse.Tree.AVLTree;

import java.util.List;
import java.util.Objects;

/**
 * Indexes {@link EuropeanStation} instances using three AVL trees:
 * <ul>
 *     <li>by latitude (lat → name);</li>
 *     <li>by longitude (lon → name);</li>
 *     <li>by time zone group (group → country → name).</li>
 * </ul>
 * <p>
 * This class provides query methods that return stations in deterministic,
 * sorted order based on these composite keys.
 */
public class StationIndex {

    private final AVLTree<LatKey, EuropeanStation> byLatitude = new AVLTree<>();
    private final AVLTree<LonKey, EuropeanStation> byLongitude = new AVLTree<>();
    private final AVLTree<TimeZoneKey, EuropeanStation> byTimeZone = new AVLTree<>();

    /**
     * Inserts a station into all AVL indexes.
     *
     * @param s non-null station to be indexed
     * @throws NullPointerException if {@code s} is null
     */
    public void addStation(EuropeanStation s) {
        Objects.requireNonNull(s, "station must not be null");

        // Latitude index: primary sort by latitude, tie-breaker by station name.
        byLatitude.insert(new LatKey(s.getLatitude(), s.getName()), s);

        // Longitude index: primary sort by longitude, tie-breaker by station name.
        byLongitude.insert(new LonKey(s.getLongitude(), s.getName()), s);

        // Time zone index: group -> country -> name.
        byTimeZone.insert(
                new TimeZoneKey(s.getTimeZoneGroup(), s.getCountry(), s.getName()),
                s
        );
    }

    /**
     * Returns all stations belonging to a given time zone group.
     * <p>
     * The result is ordered by:
     * <ol>
     *     <li>time zone group (fixed to {@code tz});</li>
     *     <li>country;</li>
     *     <li>station name.</li>
     * </ol>
     *
     * @param tz time zone group (e.g., "Europe/Lisbon")
     * @return list of stations in the given time zone group
     */
    public List<EuropeanStation> getStationsByTimeZone(String tz) {
        TimeZoneKey low = new TimeZoneKey(tz, "", "");
        // \uffff is a high Unicode value used here as a "max" sentinel for Strings.
        TimeZoneKey high = new TimeZoneKey(tz, "\uffff", "\uffff");
        return byTimeZone.rangeSearch(low, high);
    }

    /**
     * Returns all stations whose time zone group is in the inclusive
     * range {@code [tzLow, tzHigh]}.
     * <p>
     * The result is ordered by time zone group, then country, then name.
     *
     * @param tzLow  lower bound time zone group (inclusive)
     * @param tzHigh upper bound time zone group (inclusive)
     * @return list of stations in the given time zone group range
     */
    public List<EuropeanStation> getStationsByTimeZoneRange(String tzLow, String tzHigh) {
        TimeZoneKey low = new TimeZoneKey(tzLow, "", "");
        TimeZoneKey high = new TimeZoneKey(tzHigh, "\uffff", "\uffff");
        return byTimeZone.rangeSearch(low, high);
    }

    /**
     * Returns all stations whose latitude is in the inclusive range
     * {@code [min, max]}, ordered by latitude and then by station name.
     *
     * @param min minimum latitude (inclusive)
     * @param max maximum latitude (inclusive)
     * @return list of stations in the latitude range
     */
    public List<EuropeanStation> getStationsByLatitudeRange(double min, double max) {
        LatKey low = new LatKey(min, "");
        LatKey high = new LatKey(max, "\uffff");
        return byLatitude.rangeSearch(low, high);
    }

    /**
     * Returns all stations whose longitude is in the inclusive range
     * {@code [min, max]}, ordered by longitude and then by station name.
     *
     * @param min minimum longitude (inclusive)
     * @param max maximum longitude (inclusive)
     * @return list of stations in the longitude range
     */
    public List<EuropeanStation> getStationsByLongitudeRange(double min, double max) {
        LonKey low = new LonKey(min, "");
        LonKey high = new LonKey(max, "\uffff");
        return byLongitude.rangeSearch(low, high);
    }

    /**
     * Return all stations ordered by latitude (and by name in case of ties).
     */
    public List<EuropeanStation> getStationsSortedByLatitude() {
        return byLatitude.inOrderTraversal();
    }

    /**
     * Return all stations ordered by longitude (and by name in case of ties).
     */
    public List<EuropeanStation> getStationsSortedByLongitude() {
        return byLongitude.inOrderTraversal();
    }

}
