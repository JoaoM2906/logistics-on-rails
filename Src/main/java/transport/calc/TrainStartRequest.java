package transport.calc;

import java.time.LocalDateTime;

import transport.domain.operations.Route;
import transport.domain.operations.Train;

/**
 * Represents a request to run a given train starting at a given datetime.
 *
 * Now supports an optional "manualRoute" selected in the UI.
 * The effective route to be used by the simulator is:
 *
 *   - manualRoute (if not null)
 *   - otherwise train.getRoute()
 */
public class TrainStartRequest {

  private final Train train;
  private final LocalDateTime requestedDepartureTime;

  // Optional manual route selected during dispatch
  private final Route manualRoute;

  /**
   * Old constructor (backward compatible).
   * Behaves exactly as before: no manual route.
   */
  public TrainStartRequest(Train train, LocalDateTime requestedDepartureTime) {
    this(train, null, requestedDepartureTime);
  }

  /**
   * New constructor allowing a manual Route to be attached to this request.
   */
  public TrainStartRequest(Train train, Route manualRoute, LocalDateTime requestedDepartureTime) {
    if (train == null) {
      throw new IllegalArgumentException("train must not be null");
    }
    if (requestedDepartureTime == null) {
      throw new IllegalArgumentException("requestedDepartureTime must not be null");
    }
    this.train = train;
    this.manualRoute = manualRoute;
    this.requestedDepartureTime = requestedDepartureTime;
  }

  public Train getTrain() {
    return train;
  }

  public LocalDateTime getRequestedDepartureTime() {
    return requestedDepartureTime;
  }

  /**
   * Route explicitly chosen in the dispatch UI (may be null).
   */
  public Route getManualRoute() {
    return manualRoute;
  }

  /**
   * Effective route to be used by the timetable / simulator:
   * - if manualRoute != null, returns manualRoute
   * - otherwise falls back to train.getRoute()
   */
  public Route getEffectiveRoute() {
    if (manualRoute != null) {
      return manualRoute;
    }
    return train.getRoute();
  }
}
