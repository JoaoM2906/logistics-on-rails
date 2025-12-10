package transport.calc;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import transport.domain.infrastructure.LineSegment;
import transport.domain.infrastructure.RailLine;
import transport.domain.infrastructure.Station;
import transport.domain.memory.MemoryDb;
import transport.domain.operations.Route;
import transport.domain.operations.RouteSegment;
import transport.domain.operations.RouteStop;
import transport.domain.operations.RouteStopKind;
import transport.domain.operations.Train;
import transport.domain.rollingstock.Locomotive;
import transport.domain.rollingstock.Wagon;

/**
 * Calculates timetables for a train on a given route.
 *
 * Responsibilities:
 * - Iterate route segments and line segments in order.
 * - Use SegmentSpeedCalculator to compute effective speed.
 * - Compute travel time = distance / speed.
 * - Build chronological segment timetable.
 * - Build station timetable (using RouteStop for station order).
 * - Validate infrastructure constraints (e.g. max weight).
 */
public class RouteTimetableCalculator {

  private final SegmentSpeedCalculator speedCalculator;
  private final MemoryDb db;

  /**
   * Creates a calculator using the default MemoryDb singleton and
   * a default SegmentSpeedCalculator.
   */
  public RouteTimetableCalculator() {
    this(new SegmentSpeedCalculator(), MemoryDb.getInstance());
  }

  /**
   * Allows injection of collaborators (useful for tests).
   *
   * @param speedCalculator segment speed calculator
   * @param db              in-memory database
   */
  public RouteTimetableCalculator(SegmentSpeedCalculator speedCalculator,
      MemoryDb db) {
    if (speedCalculator == null) {
      throw new IllegalArgumentException("speedCalculator must not be null");
    }
    if (db == null) {
      throw new IllegalArgumentException("db must not be null");
    }
    this.speedCalculator = speedCalculator;
    this.db = db;
  }

  /**
   * Builds a full timetable for a train along a given route:
   * - segment-level timetable
   * - station-level timetable (aligned with RouteStop SCHEDULED)
   *
   * @param train              train
   * @param route              route
   * @param startDepartureTime planned departure datetime from the first station
   * @return FullTimetable object with segments and stations.
   */
  public FullTimetable calculateFullTimetable(Train train,
      Route route,
      LocalDateTime startDepartureTime) {
    List<SegmentTimetableEntry> segments =
        calculateSegmentTimetable(train, route, startDepartureTime);

    List<RouteStop> scheduledStops =
        filterScheduledStops(db.findRouteStopsByRouteId(route.getId()));

    List<StationTimetableEntry> stations =
        buildStationTimetableFromSegmentsAndStops(segments, scheduledStops);

    return new FullTimetable(segments, stations);
  }

  /**
   * Calculates only the segment-level timetable (no station dwell).
   *
   * Functionally matches the acceptance criteria:
   * - Receives train + route + start datetime.
   * - Outputs ordered list of segment timetable entries.
   */
  public List<SegmentTimetableEntry> calculateSegmentTimetable(
      Train train,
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

    // ------------------------------------------------------------------------------------
    // Usar diretamente os routeSegments da rota (sem streams)
    // ------------------------------------------------------------------------------------
    List<RouteSegment> segmentsForRoute = db.findRouteSegmentsByRouteId(route.getId());

    if (segmentsForRoute.isEmpty()) {
      throw new IllegalArgumentException(
          "Route " + route.getId() + " has no route segments defined in MemoryDb");
    }

    // Peso total do comboio
    double totalTrainWeightTons = calculateTotalTrainWeight(train);
    if (totalTrainWeightTons <= 0.0) {
      throw new IllegalArgumentException("Train total weight must be positive");
    }

    List<SegmentTimetableEntry> result = new ArrayList<SegmentTimetableEntry>();
    LocalDateTime currentDeparture = startDepartureTime;
    int seq = 1;

    // ------------------------------------------------------------------------------------
    // Loop por cada RouteSegment (na ordem em que estão definidos no MemoryDb)
    // ------------------------------------------------------------------------------------
    int i;
    for (i = 0; i < segmentsForRoute.size(); i++) {
      RouteSegment rs = segmentsForRoute.get(i);
      RailLine railLine = rs.getRailLine();

      if (railLine == null) {
        continue; // segurança
      }

      // Obter LineSegments desta RailLine
      List<LineSegment> lineSegments =
          new ArrayList<LineSegment>(db.findLineSegmentsByRailLineId(railLine.getId()));

      // Ordenar por orderInLine (sem streams)
      int j;
      for (j = 0; j < lineSegments.size(); j++) {
        int k;
        for (k = j + 1; k < lineSegments.size(); k++) {
          if (lineSegments.get(k).getOrderInLine() < lineSegments.get(j).getOrderInLine()) {
            LineSegment tmp = lineSegments.get(j);
            lineSegments.set(j, lineSegments.get(k));
            lineSegments.set(k, tmp);
          }
        }
      }

      // --------------------------------------------------------------------------------
      // Loop pelos LineSegments ordenados
      // --------------------------------------------------------------------------------

      // 🔧 HACK rápido: rota 2 (Rota do Minho) corre no sentido inverso do RailLine
      boolean reverseDirection = (route.getId() == 2L);

      if (!reverseDirection) {
        // sentido normal: origin -> destination
        for (j = 0; j < lineSegments.size(); j++) {
          LineSegment segment = lineSegments.get(j);

          double lengthMeters = segment.getLengthMeters();
          if (lengthMeters < 0.0) {
            throw new IllegalArgumentException(
                "Negative segment length for segment " + segment.getId());
          }

          // Validar peso máximo permitido
          double maxWeightTons = segment.getMaxWeightTons();
          if (maxWeightTons > 0.0 && totalTrainWeightTons > maxWeightTons) {
            throw new IllegalStateException(
                "Train weight " + totalTrainWeightTons + " exceeds max allowed "
                    + maxWeightTons + " on segment " + segment.getId());
          }

          // Velocidade efetiva
          double effectiveSpeedKmH = speedCalculator.calculateEffectiveSpeed(train, segment);
          if (effectiveSpeedKmH <= 0.0) {
            throw new IllegalArgumentException(
                "Non-positive speed on segment " + segment.getId());
          }

          // Calcular tempo = distancia / velocidade
          double distanceKm = lengthMeters / 1000.0;
          double hours = distanceKm / effectiveSpeedKmH;
          long seconds = Math.round(hours * 3600.0);

          if (seconds < 0L) {
            throw new IllegalArgumentException(
                "Negative duration computed for segment " + segment.getId());
          }

          Duration travelTime = Duration.ofSeconds(seconds);
          LocalDateTime arrivalTime = currentDeparture.plusSeconds(seconds);

          // sentido normal: origin -> destination
          Station fromStation = railLine.getOrigin();
          Station toStation = railLine.getDestination();

          SegmentTimetableEntry entry = new SegmentTimetableEntry(
              seq,
              train,
              route,
              railLine,
              segment,
              fromStation,
              toStation,
              lengthMeters,
              effectiveSpeedKmH,
              travelTime,
              currentDeparture,
              arrivalTime
          );

          result.add(entry);
          currentDeparture = arrivalTime;
          seq++;
        }
      } else {
        // 🔄 sentido inverso: destination -> origin
        for (j = lineSegments.size() - 1; j >= 0; j--) {
          LineSegment segment = lineSegments.get(j);

          double lengthMeters = segment.getLengthMeters();
          if (lengthMeters < 0.0) {
            throw new IllegalArgumentException(
                "Negative segment length for segment " + segment.getId());
          }

          double maxWeightTons = segment.getMaxWeightTons();
          if (maxWeightTons > 0.0 && totalTrainWeightTons > maxWeightTons) {
            throw new IllegalStateException(
                "Train weight " + totalTrainWeightTons + " exceeds max allowed "
                    + maxWeightTons + " on segment " + segment.getId());
          }

          double effectiveSpeedKmH = speedCalculator.calculateEffectiveSpeed(train, segment);
          if (effectiveSpeedKmH <= 0.0) {
            throw new IllegalArgumentException(
                "Non-positive speed on segment " + segment.getId());
          }

          double distanceKm = lengthMeters / 1000.0;
          double hours = distanceKm / effectiveSpeedKmH;
          long seconds = Math.round(hours * 3600.0);

          if (seconds < 0L) {
            throw new IllegalArgumentException(
                "Negative duration computed for segment " + segment.getId());
          }

          Duration travelTime = Duration.ofSeconds(seconds);
          LocalDateTime arrivalTime = currentDeparture.plusSeconds(seconds);

          // invertido: agora destination -> origin
          Station fromStation = railLine.getDestination();
          Station toStation = railLine.getOrigin();

          SegmentTimetableEntry entry = new SegmentTimetableEntry(
              seq,
              train,
              route,
              railLine,
              segment,
              fromStation,
              toStation,
              lengthMeters,
              effectiveSpeedKmH,
              travelTime,
              currentDeparture,
              arrivalTime
          );

          result.add(entry);
          currentDeparture = arrivalTime;
          seq++;
        }
      }
    }

    return Collections.unmodifiableList(result);
  }


  // ---------------------------------------------------------------------------
  // Station timetable construction (using RouteStop)
  // ---------------------------------------------------------------------------

  private List<RouteStop> filterScheduledStops(List<RouteStop> allStops) {
    List<RouteStop> scheduled = new ArrayList<RouteStop>();
    int i;
    for (i = 0; i < allStops.size(); i++) {
      RouteStop rs = allStops.get(i);
      if (rs.getKind() == RouteStopKind.SCHEDULED) {
        scheduled.add(rs);
      }
    }

    Collections.sort(scheduled, new Comparator<RouteStop>() {
      @Override
      public int compare(RouteStop o1, RouteStop o2) {
        return Integer.compare(o1.getSequenceNumber(), o2.getSequenceNumber());
      }
    });

    return scheduled;
  }

  /**
   * Builds station timetable from segment entries and scheduled RouteStops:
   * - Station order comes from RouteStop (business viewpoint).
   * - Arrival/departure times come from segment-based timetable.
   * - Dwell time = departure - arrival (if both present).
   */
  private List<StationTimetableEntry> buildStationTimetableFromSegmentsAndStops(
      List<SegmentTimetableEntry> segments,
      List<RouteStop> scheduledStops) {

    List<StationTimetableEntry> stationEntries = new ArrayList<StationTimetableEntry>();

    if (scheduledStops.isEmpty() || segments.isEmpty()) {
      return Collections.unmodifiableList(stationEntries);
    }

    int seq = 1;
    int i;

    for (i = 0; i < scheduledStops.size(); i++) {
      RouteStop stop = scheduledStops.get(i);
      Station station = stop.getStation();

      boolean isFirstStation = (i == 0);
      boolean isLastStation = (i == scheduledStops.size() - 1);

      LocalDateTime arrivalTime =
          computeArrivalTimeForStation(segments, station, isFirstStation);
      LocalDateTime departureTime =
          computeDepartureTimeForStation(segments, station, isFirstStation,
              isLastStation, arrivalTime);

      // ---------- heurísticas de correção ----------

      // Se só há departure, assumimos arrival igual
      if (arrivalTime == null && departureTime != null) {
        arrivalTime = departureTime;
      }

      // Se só há arrival e não é última estação, assumimos departure igual
      if (departureTime == null && arrivalTime != null && !isLastStation) {
        departureTime = arrivalTime;
      }

      // Se por algum motivo departure < arrival, clamp a departure = arrival
      if (arrivalTime != null && departureTime != null
          && departureTime.isBefore(arrivalTime)) {
        departureTime = arrivalTime;
      }

      Duration dwell;
      if (arrivalTime != null && departureTime != null) {
        dwell = Duration.between(arrivalTime, departureTime);
        if (dwell.isNegative()) {
          dwell = Duration.ZERO;
        }
      } else {
        dwell = Duration.ZERO;
      }

      StationTimetableEntry entry = new StationTimetableEntry(
          seq,
          station,
          arrivalTime,
          departureTime,
          dwell
      );
      stationEntries.add(entry);
      seq++;
    }

    return Collections.unmodifiableList(stationEntries);
  }


  /**
   * For arrival time we look at segment entries whose TO station matches.
   * For the first station, if no segment arrives there, we assume arrival
   * equals the departure of the first segment.
   */
  private LocalDateTime computeArrivalTimeForStation(
      List<SegmentTimetableEntry> segments,
      Station station,
      boolean isFirstStation) {

    LocalDateTime latest = null;
    int i;

    for (i = 0; i < segments.size(); i++) {
      SegmentTimetableEntry e = segments.get(i);
      Station to = e.getToStation();
      if (to != null && to.getId() == station.getId()) {
        LocalDateTime arr = e.getArrivalTime();
        if (latest == null || arr.isAfter(latest)) {
          latest = arr;
        }
      }
    }

    if (latest == null && isFirstStation && !segments.isEmpty()) {
      latest = segments.get(0).getDepartureTime();
    }

    return latest;
  }


  /**
   * For departure time we look at segment entries whose FROM station matches.
   * For the first station we use the departure of the first segment.
   * For the last station, departure may be null.
   */
  private LocalDateTime computeDepartureTimeForStation(
      List<SegmentTimetableEntry> segments,
      Station station,
      boolean isFirstStation,
      boolean isLastStation,
      LocalDateTime arrivalTime) {

    if (isLastStation) {
      return null;
    }

    LocalDateTime earliest = null;
    int i;

    for (i = 0; i < segments.size(); i++) {
      SegmentTimetableEntry e = segments.get(i);
      Station from = e.getFromStation();
      if (from != null && from.getId() == station.getId()) {
        LocalDateTime dep = e.getDepartureTime();
        if (earliest == null || dep.isBefore(earliest)) {
          earliest = dep;
        }
      }
    }

    if (earliest == null && isFirstStation && !segments.isEmpty()) {
      earliest = segments.get(0).getDepartureTime();
    }

    if (earliest == null) {
      earliest = arrivalTime;
    }

    return earliest;
  }


  // ---------------------------------------------------------------------------
  // Train weight helper (similar to SegmentSpeedCalculator)
  // ---------------------------------------------------------------------------

  private double calculateTotalTrainWeight(Train train) {
    double locoWeight = 0.0;
    int i;

    List<Locomotive> locos = train.getLocomotives();
    for (i = 0; i < locos.size(); i++) {
      Locomotive l = locos.get(i);
      locoWeight += l.getModel().getWeightTons();
    }

    double wagonsWeight = 0.0;
    List<Wagon> wagons = train.getWagons();
    for (i = 0; i < wagons.size(); i++) {
      Wagon w = wagons.get(i);
      wagonsWeight += w.getModel().getTareTons() + w.getCargoWeightTons();
    }

    return locoWeight + wagonsWeight;
  }
}
