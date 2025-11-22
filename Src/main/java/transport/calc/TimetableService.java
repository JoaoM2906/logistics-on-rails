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
   * Builds a full timetable for a train, looking up train + route via MemoryDb.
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

    return calculator.calculateFullTimetable(train, route, startDepartureTime);
  }
}
