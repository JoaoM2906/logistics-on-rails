// src/warehouse/Domain/Line.java
package warehouse.Domain;

/**
 * Immutable representation of a line between two stations.
 * <p>
 * Exactly matches the 5-column CSV format:
 * departure_stid,arrival_stid,dist,capacity,cost
 * <p>
 * All validation is performed in LineCsvMapper — this class trusts its input.
 */
public class Line {

  private final int departureStationId;
  private final int arrivalStationId;
  private final double distance;
  private final int capacity;
  private final double cost;

  /**
   * Creates a new Line from a validated CSV row.
   * <p>
   * Order and types exactly match LineCsvMapper output.
   */
  public Line(
      int departureStationId,
      int arrivalStationId,
      double distance,
      int capacity,
      double cost) {

    this.departureStationId = departureStationId;
    this.arrivalStationId = arrivalStationId;
    this.distance = distance;
    this.capacity = capacity;
    this.cost = cost;
  }

  // --- Getters ---

  public int getDepartureStationId() {
    return departureStationId;
  }

  public int getArrivalStationId() {
    return arrivalStationId;
  }

  public double getDistance() {
    return distance;
  }

  public int getCapacity() {
    return capacity;
  }

  public double getCost() {
    return cost;
  }

  @Override
  public String toString() {
    return String.format(
        "%5d -> %5d | dist=%8.4f | cap=%3d | cost=%10.6f",
        departureStationId, arrivalStationId, distance, capacity, cost
    );
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Line l)) {
      return false;
    }

    return departureStationId == l.departureStationId
        && arrivalStationId == l.arrivalStationId
        && Double.compare(l.distance, distance) == 0
        && capacity == l.capacity
        && Double.compare(l.cost, cost) == 0;
  }

  @Override
  public int hashCode() {
    return java.util.Objects.hash(
        departureStationId, arrivalStationId, distance, capacity, cost
    );
  }
}
