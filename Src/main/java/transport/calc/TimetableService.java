package transport.calc;

import java.time.LocalDateTime;

import transport.domain.memory.MemoryDb;
import transport.domain.operations.Route;
import transport.domain.operations.Train;

/**
 * High-level service to build timetables for trains.
 *
 * This hides MemoryDb and calculator details from callers.
 */
public class TimetableService {

  private final MemoryDb db;
  private final RouteTimetableCalculator calculator;

  public TimetableService() {
    this.db = MemoryDb.getInstance();
    this.calculator = new RouteTimetableCalculator();
  }

  public TimetableService(MemoryDb db, RouteTimetableCalculator calculator) {
    if (db == null) {
      throw new IllegalArgumentException("db must not be null");
    }
    if (calculator == null) {
      throw new IllegalArgumentException("calculator must not be null");
    }
    this.db = db;
    this.calculator = calculator;
  }

  /**
   * Original API: builds a full timetable for a train, looking up train + route via MemoryDb.
   *
   * @param trainId            id of the train
   * @param startDepartureTime planned departure time from the first station
   * @return FullTimetable with segment and station entries
   */
  public FullTimetable buildTimetableForTrain(long trainId,
      LocalDateTime startDepartureTime) {

    Train train = db.findTrainById(trainId);
    if (train == null) {
      throw new IllegalArgumentException("Unknown train id " + trainId);
    }

    Route route = train.getRoute();
    if (route == null) {
      throw new IllegalStateException("Train " + trainId + " has no route");
    }

    return buildTimetableForTrain(train, route, startDepartureTime);
  }

  /**
   * New API: builds a full timetable for a specific Train + Route pair.
   * This allows the dispatch UI to override the route manually.
   *
   * @param train              train instance
   * @param route              route to be used (must not be null)
   * @param startDepartureTime planned departure datetime
   * @return FullTimetable
   */
  public FullTimetable buildTimetableForTrain(Train train,
      Route route,
      LocalDateTime startDepartureTime) {
    if (train == null) {
      throw new IllegalArgumentException("train must not be null");
    }
    if (route == null) {
      throw new IllegalArgumentException("route must not be null");
    }
    if (startDepartureTime == null) {
      throw new IllegalArgumentException("startDepartureTime must not be null");
    }
    return calculator.calculateFullTimetable(train, route, startDepartureTime);
  }
}
