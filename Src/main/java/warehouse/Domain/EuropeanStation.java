package warehouse.Domain;

/**
 * Immutable representation of a railway/airport station.
 * <p>
 * Exactly matches the 9-column stations.csv format:
 * country;time_zone;time_zone_group;station;latitude;longitude;is_city;is_main_station;is_airport
 * <p>
 * All validation is performed in StationCsvMapper — this class trusts its input.
 */
public class EuropeanStation {

  private final String country;          // e.g. "FR", "PT"
  private final String timeZone;         // e.g. "('Europe/Paris',)"
  private final String timeZoneGroup;    // e.g. "CET", "WET"
  private final String name;             // e.g. "Lisboa - Santa Apolónia"
  private final double latitude;
  private final double longitude;
  private final boolean isCity;
  private final boolean isMainStation;
  private final boolean isAirport;

  /**
   * Creates a new Station from a validated CSV row.
   * <p>
   * Order and types exactly match StationCsvMapper output.
   */
  public EuropeanStation(String country,
      String timeZone,
      String timeZoneGroup,
      String name,
      double latitude,
      double longitude,
      boolean isCity,
      boolean isMainStation,
      boolean isAirport) {

    this.country = country;
    this.timeZone = timeZone;
    this.timeZoneGroup = timeZoneGroup;
    this.name = name;
    this.latitude = latitude;
    this.longitude = longitude;
    this.isCity = isCity;
    this.isMainStation = isMainStation;
    this.isAirport = isAirport;
  }

  // --- Getters ---
  public String getCountry() {
    return country;
  }

  public String getTimeZone() {
    return timeZone;
  }

  public String getTimeZoneGroup() {
    return timeZoneGroup;
  }

  public String getName() {
    return name;
  }

  public double getLatitude() {
    return latitude;
  }

  public double getLongitude() {
    return longitude;
  }

  public boolean isCity() {
    return isCity;
  }

  public boolean isMainStation() {
    return isMainStation;
  }

  public boolean isAirport() {
    return isAirport;
  }

  @Override
  public String toString() {
    return String.format("%-45s | %8.5f, %9.5f | %-2s | %-4s | %s%s%s",
        name, latitude, longitude, country, timeZoneGroup,
        isMainStation ? " MAIN" : "",
        isCity ? " CITY" : "",
        isAirport ? " APT" : "");
  }

  @Override
  public boolean equals(Object o) {
      if (!(o instanceof EuropeanStation s)) {
          return false;
      }
    return Double.compare(s.latitude, latitude) == 0 &&
        Double.compare(s.longitude, longitude) == 0 &&
        isCity == s.isCity &&
        isMainStation == s.isMainStation &&
        isAirport == s.isAirport &&
        country.equals(s.country) &&
        timeZone.equals(s.timeZone) &&
        timeZoneGroup.equals(s.timeZoneGroup) &&
        name.equals(s.name);
  }

  @Override
  public int hashCode() {
    return java.util.Objects.hash(country, timeZone, timeZoneGroup, name,
        latitude, longitude, isCity, isMainStation, isAirport);
  }
}