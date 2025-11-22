package transport.calc;

import java.time.LocalDateTime;

import transport.domain.operations.Train;

/**
 * Represents a request to run a given train starting at a given datetime.
 */
public class TrainStartRequest {

  private final Train train;
  private final LocalDateTime requestedDepartureTime;

  public TrainStartRequest(Train train, LocalDateTime requestedDepartureTime) {
    this.train = train;
    this.requestedDepartureTime = requestedDepartureTime;
  }

  public Train getTrain() {
    return train;
  }

  public LocalDateTime getRequestedDepartureTime() {
    return requestedDepartureTime;
  }
}
