package transport.model;

import java.time.LocalDateTime;

public class ScheduledRouteStop {

    private final int sequenceNumber;
    private final Station stationId;
    private final LocalDateTime plannedArrival;
    private final LocalDateTime plannedDeparture;

    public ScheduledRouteStop(int sequenceNumber,
                              Station stationId,
                              LocalDateTime plannedArrival,
                              LocalDateTime plannedDeparture) {

        if (sequenceNumber < 0)
            throw new IllegalArgumentException("Sequence number must be >= 0");

        if (stationId == null)
            throw new IllegalArgumentException("Station is required");

        if (plannedArrival != null && plannedDeparture != null &&
                plannedDeparture.isBefore(plannedArrival)) {
            throw new IllegalArgumentException("Departure cannot be before arrival");
        }

        this.sequenceNumber = sequenceNumber;
        this.stationId = stationId;
        this.plannedArrival = plannedArrival;
        this.plannedDeparture = plannedDeparture;
    }

    public int sequenceNumber() {
        return sequenceNumber;
    }

    public Station station() {
        return stationId;
    }

    public LocalDateTime plannedArrival() {
        return plannedArrival;
    }

    public LocalDateTime plannedDeparture() {
        return plannedDeparture;
    }

    @Override
    public String toString() {
        return "Scheduled Stop " + sequenceNumber +
                " at " + stationId.name();
    }
}
