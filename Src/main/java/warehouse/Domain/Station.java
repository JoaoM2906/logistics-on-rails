// src/warehouse/Domain/Station.java
package warehouse.Domain;

/**
 * Immutable representation of a station.
 * <p>
 * Exactly matches the 6-column stations.csv format:
 * Station id,Station,Lat,Lon,CoordX,CoordY
 * <p>
 * All validation is performed in StationCsvMapper — this class trusts its input.
 */
public class Station {

  private final int id;
  private final String name;
  private final double latitude;
  private final double longitude;
  private final double coordX;
  private final double coordY;

  /**
   * Creates a new Station from a validated CSV row.
   * <p>
   * Order and types exactly match StationCsvMapper output.
   */
  public Station(
      int id,
      String name,
      double latitude,
      double longitude,
      double coordX,
      double coordY) {

    this.id = id;
    this.name = name;
    this.latitude = latitude;
    this.longitude = longitude;
    this.coordX = coordX;
    this.coordY = coordY;
  }

  // --- Getters ---

  public int getId() {
    return id;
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

  public double getCoordX() {
    return coordX;
  }

  public double getCoordY() {
    return coordY;
  }

  @Override
  public String toString() {
    return String.format(
        "%-30s | %8.5f, %9.5f | X=%10.2f Y=%10.2f",
        name, latitude, longitude, coordX, coordY
    );
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Station s)) {
      return false;
    }

    return id == s.id
        && Double.compare(s.latitude, latitude) == 0
        && Double.compare(s.longitude, longitude) == 0
        && Double.compare(s.coordX, coordX) == 0
        && Double.compare(s.coordY, coordY) == 0
        && name.equals(s.name);
  }

  @Override
  public int hashCode() {
    return java.util.Objects.hash(
        id, name, latitude, longitude, coordX, coordY
    );
  }
}
