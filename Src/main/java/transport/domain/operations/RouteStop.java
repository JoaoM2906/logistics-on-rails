package transport.domain.operations;
import transport.domain.infrastructure.Station;


import java.time.LocalDateTime;
import java.util.Optional;

/**
 * A stop in a route, either planned or executed.
 * For executed stops, times correspond to real timestamps from the DB.
 */
public class RouteStop {

  private final RouteStopKind kind;
  private final Route route;
  private final int sequenceNumber;
  private final Station station;
  private final LocalDateTime arrivalTime;
  private final LocalDateTime departureTime; // may be null (final station)

  public RouteStop(RouteStopKind kind,
      Route route,
      int sequenceNumber,
      Station station,
      LocalDateTime arrivalTime,
      LocalDateTime departureTime) {
    this.kind = kind;
    this.route = route;
    this.sequenceNumber = sequenceNumber;
    this.station = station;
    this.arrivalTime = arrivalTime;
    this.departureTime = departureTime;
  }

  public RouteStopKind getKind() {
    return kind;
  }

  public Route getRoute() {
    return route;
  }

  public int getSequenceNumber() {
    return sequenceNumber;
  }

  public Station getStation() {
    return station;
  }

  public LocalDateTime getArrivalTime() {
    return arrivalTime;
  }

  public Optional<LocalDateTime> getDepartureTime() {
    return Optional.ofNullable(departureTime);
  }
}
