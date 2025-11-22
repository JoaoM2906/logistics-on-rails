package transport.calc;

import java.time.Duration;
import java.time.LocalDateTime;

import transport.domain.infrastructure.Station;

/**
 * Timetable information for a station on a route:
 * arrival, departure and dwell time (time stopped).
 */
public class StationTimetableEntry {

  private final int sequenceNumber;
  private final Station station;
  private final LocalDateTime arrivalTime;
  private final LocalDateTime departureTime;
  private final Duration dwellTime;

  public StationTimetableEntry(int sequenceNumber,
      Station station,
      LocalDateTime arrivalTime,
      LocalDateTime departureTime,
      Duration dwellTime) {
    this.sequenceNumber = sequenceNumber;
    this.station = station;
    this.arrivalTime = arrivalTime;
    this.departureTime = departureTime;
    this.dwellTime = dwellTime;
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

  public LocalDateTime getDepartureTime() {
    return departureTime;
  }

  public Duration getDwellTime() {
    return dwellTime;
  }
}
