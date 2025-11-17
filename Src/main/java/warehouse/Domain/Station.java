package warehouse.Domain;

import java.util.Objects;

/**
 * Simple immutable domain model representing a station.
 * <p>
 * This class is intentionally lightweight and only provides the fields
 * required by the indexing logic: name, country, time zone group,
 * latitude and longitude.
 */
public final class Station {

    private final String name;
    private final String country;
    private final String timeZoneGroup;
    private final double latitude;
    private final double longitude;

    /**
     * Creates a new station.
     *
     * @param name          station name
     * @param country       country code or name
     * @param timeZoneGroup time zone group (e.g., "Europe/Lisbon")
     * @param latitude      station latitude in degrees
     * @param longitude     station longitude in degrees
     */
    public Station(String name,
                   String country,
                   String timeZoneGroup,
                   double latitude,
                   double longitude) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.country = Objects.requireNonNull(country, "country must not be null");
        this.timeZoneGroup = Objects.requireNonNull(timeZoneGroup, "timeZoneGroup must not be null");
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * Name of the station.
     */
    public String getName() {
        return name;
    }

    /**
     * Country code or name associated with the station.
     */
    public String getCountry() {
        return country;
    }

    /**
     * Time zone group used for indexing (e.g., "Europe/Lisbon").
     */
    public String getTimeZoneGroup() {
        return timeZoneGroup;
    }

    /**
     * Latitude in degrees.
     */
    public double getLatitude() {
        return latitude;
    }

    /**
     * Longitude in degrees.
     */
    public double getLongitude() {
        return longitude;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Station)) return false;
        Station station = (Station) o;
        return Double.compare(station.latitude, latitude) == 0 &&
                Double.compare(station.longitude, longitude) == 0 &&
                name.equals(station.name) &&
                country.equals(station.country) &&
                timeZoneGroup.equals(station.timeZoneGroup);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, country, timeZoneGroup, latitude, longitude);
    }

    @Override
    public String toString() {
        return "Station{" +
                "name='" + name + '\'' +
                ", country='" + country + '\'' +
                ", timeZoneGroup='" + timeZoneGroup + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                '}';
    }
}