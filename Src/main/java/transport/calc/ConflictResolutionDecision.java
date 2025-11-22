package transport.calc;

import java.time.Duration;
import java.time.LocalDateTime;

import transport.domain.infrastructure.Siding;
import transport.domain.infrastructure.Station;
import transport.domain.operations.Train;

/**
 * Describes how a particular conflict was resolved: which train was delayed,
 * where it waits (station or siding), and for how long.
 */
public class ConflictResolutionDecision {

  private final SegmentConflict conflict;
  private final Train delayedTrain;
  private final Station waitingStation;
  private final Siding waitingSiding;
  private final Duration delay;
  private final LocalDateTime newDepartureTimeFromOrigin; // may be null

  public ConflictResolutionDecision(SegmentConflict conflict,
      Train delayedTrain,
      Station waitingStation,
      Siding waitingSiding,
      Duration delay,
      LocalDateTime newDepartureTimeFromOrigin) {
    this.conflict = conflict;
    this.delayedTrain = delayedTrain;
    this.waitingStation = waitingStation;
    this.waitingSiding = waitingSiding;
    this.delay = delay;
    this.newDepartureTimeFromOrigin = newDepartureTimeFromOrigin;
  }

  public SegmentConflict getConflict() {
    return conflict;
  }

  public Train getDelayedTrain() {
    return delayedTrain;
  }

  public Station getWaitingStation() {
    return waitingStation;
  }

  public Siding getWaitingSiding() {
    return waitingSiding;
  }

  public Duration getDelay() {
    return delay;
  }

  public LocalDateTime getNewDepartureTimeFromOrigin() {
    return newDepartureTimeFromOrigin;
  }
}
