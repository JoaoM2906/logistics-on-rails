package transport.dto;

import java.time.LocalDateTime;

public final class RouteStopDto {
  private final int sequenceNumber;
  private final long facilityId;
  private final LocalDateTime plannedArrival;
  private final LocalDateTime plannedDeparture; // nullable

  public RouteStopDto(int sequenceNumber, long facilityId, LocalDateTime plannedArrival, LocalDateTime plannedDeparture) {
    this.sequenceNumber = sequenceNumber;
    this.facilityId = facilityId;
    this.plannedArrival = plannedArrival;
    this.plannedDeparture = plannedDeparture;
  }

  public int getSequenceNumber() { return sequenceNumber; }
  public long getFacilityId() { return facilityId; }
  public LocalDateTime getPlannedArrival() { return plannedArrival; }
  public LocalDateTime getPlannedDeparture() { return plannedDeparture; }
}
