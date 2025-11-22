package transport.calc;

import java.time.Duration;
import java.time.LocalDateTime;

import transport.domain.infrastructure.LineSegment;
import transport.domain.infrastructure.RailLine;
import transport.domain.infrastructure.Station;
import transport.domain.operations.Route;
import transport.domain.operations.Train;

/**
 * Represents the calculated timetable information for a single line segment
 * of a train's journey along a route.
 */
public class SegmentTimetableEntry {

  private final int sequenceNumber;
  private final Train train;
  private final Route route;
  private final RailLine railLine;
  private final LineSegment lineSegment;
  private final Station fromStation;
  private final Station toStation;
  private final double distanceMeters;
  private final double effectiveSpeedKmH;
  private final Duration travelTime;
  private final LocalDateTime departureTime;
  private final LocalDateTime arrivalTime;

  public SegmentTimetableEntry(int sequenceNumber,
      Train train,
      Route route,
      RailLine railLine,
      LineSegment lineSegment,
      Station fromStation,
      Station toStation,
      double distanceMeters,
      double effectiveSpeedKmH,
      Duration travelTime,
      LocalDateTime departureTime,
      LocalDateTime arrivalTime) {
    this.sequenceNumber = sequenceNumber;
    this.train = train;
    this.route = route;
    this.railLine = railLine;
    this.lineSegment = lineSegment;
    this.fromStation = fromStation;
    this.toStation = toStation;
    this.distanceMeters = distanceMeters;
    this.effectiveSpeedKmH = effectiveSpeedKmH;
    this.travelTime = travelTime;
    this.departureTime = departureTime;
    this.arrivalTime = arrivalTime;
  }

  public int getSequenceNumber() {
    return sequenceNumber;
  }

  public Train getTrain() {
    return train;
  }

  public Route getRoute() {
    return route;
  }

  public RailLine getRailLine() {
    return railLine;
  }

  public LineSegment getLineSegment() {
    return lineSegment;
  }

  public Station getFromStation() {
    return fromStation;
  }

  public Station getToStation() {
    return toStation;
  }

  public double getDistanceMeters() {
    return distanceMeters;
  }

  public double getEffectiveSpeedKmH() {
    return effectiveSpeedKmH;
  }

  public Duration getTravelTime() {
    return travelTime;
  }

  public LocalDateTime getDepartureTime() {
    return departureTime;
  }

  public LocalDateTime getArrivalTime() {
    return arrivalTime;
  }
}
