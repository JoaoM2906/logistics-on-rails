package transport.calc;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import transport.domain.infrastructure.Siding;
import transport.domain.infrastructure.Station;
import transport.domain.memory.MemoryDb;
import transport.domain.operations.Train;
import transport.domain.rollingstock.Locomotive;
import transport.domain.rollingstock.Wagon;

/**
 * High-level module that:
 * - builds timetables for multiple trains
 * - detects conflicts on single-track segments
 * - resolves conflicts by delaying trains at a siding (if possible) or
 *   at the station before the crossing, updating downstream times.
 */
public class TrafficSimulator {

  private final TimetableService timetableService;
  private final ConflictDetector conflictDetector;
  private final MemoryDb db;

  public TrafficSimulator() {
    this(new TimetableService(), new ConflictDetector(), MemoryDb.getInstance());
  }

  public TrafficSimulator(TimetableService timetableService,
      ConflictDetector conflictDetector,
      MemoryDb db) {
    if (timetableService == null) {
      throw new IllegalArgumentException("timetableService must not be null");
    }
    if (conflictDetector == null) {
      throw new IllegalArgumentException("conflictDetector must not be null");
    }
    if (db == null) {
      throw new IllegalArgumentException("db must not be null");
    }
    this.timetableService = timetableService;
    this.conflictDetector = conflictDetector;
    this.db = db;
  }

  public ConflictResolutionResult simulate(List<TrainStartRequest> requests) {
    if (requests == null) {
      throw new IllegalArgumentException("requests must not be null");
    }

    List<TrainStartRequest> input = new ArrayList<TrainStartRequest>(requests);

    // Ordenar por hora pedida
    int i;
    for (i = 0; i < input.size(); i++) {
      int j;
      for (j = i + 1; j < input.size(); j++) {
        if (input.get(j).getRequestedDepartureTime()
            .isBefore(input.get(i).getRequestedDepartureTime())) {
          TrainStartRequest tmp = input.get(i);
          input.set(i, input.get(j));
          input.set(j, tmp);
        }
      }
    }

    List<FullTimetable> finalTimetables = new ArrayList<FullTimetable>();
    List<SegmentConflict> allOriginalConflicts = new ArrayList<SegmentConflict>();
    List<ConflictResolutionDecision> decisions = new ArrayList<ConflictResolutionDecision>();

    TimetableAdjuster adjuster = new TimetableAdjuster();

    // Processar cada comboio
    for (i = 0; i < input.size(); i++) {
      TrainStartRequest req = input.get(i);
      Train train = req.getTrain();
      LocalDateTime plannedStart = req.getRequestedDepartureTime();

      FullTimetable currentTimetable =
          timetableService.buildTimetableForTrain(train.getId(), plannedStart);

      boolean resolved = false;
      int safetyLoops = 0;

      while (!resolved) {
        safetyLoops++;
        if (safetyLoops > 50) {
          throw new IllegalStateException(
              "Too many iterations while resolving conflicts for train " + train.getId());
        }

        List<FullTimetable> temp = new ArrayList<FullTimetable>(finalTimetables);
        temp.add(currentTimetable);

        List<SegmentConflict> conflicts = conflictDetector.detectConflicts(temp);

        // Guardar todos conflitos originais
        int c;
        for (c = 0; c < conflicts.size(); c++) {
          SegmentConflict conf = conflicts.get(c);
          if (!containsConflict(allOriginalConflicts, conf)) {
            allOriginalConflicts.add(conf);
          }
        }

        // Filtrar conflitos deste comboio
        List<SegmentConflict> conflictsForThisTrain = new ArrayList<SegmentConflict>();
        for (c = 0; c < conflicts.size(); c++) {
          SegmentConflict conf = conflicts.get(c);
          if (conf.getTrain1().getId() == train.getId()
              || conf.getTrain2().getId() == train.getId()) {
            conflictsForThisTrain.add(conf);
          }
        }

        if (conflictsForThisTrain.isEmpty()) {
          finalTimetables.add(currentTimetable);
          resolved = true;
        } else {

          SegmentConflict earliest = findEarliestConflict(conflictsForThisTrain);

          SegmentTimetableEntry e1 = earliest.getEntry1();
          SegmentTimetableEntry e2 = earliest.getEntry2();

          SegmentTimetableEntry thisEntry =
              (e1.getTrain().getId() == train.getId()) ? e1 : e2;

          LocalDateTime thisStartOnSegment = thisEntry.getDepartureTime();
          LocalDateTime conflictEnd = earliest.getConflictEnd();

          long delaySeconds =
              Duration.between(thisStartOnSegment, conflictEnd).getSeconds() + 60;
          if (delaySeconds < 60) {
            delaySeconds = 60;
          }

          Duration delay = Duration.ofSeconds(delaySeconds);

          // 1) Procurar siding compatível
          Siding chosenSiding = findCompatibleSidingForConflict(earliest, train);

          // 2) Estação antes do segmento para aplicar o delay ao horário
          Station waitingStationForTime =
              findStationBeforeSegment(currentTimetable,
                  thisEntry.getLineSegment(),
                  thisStartOnSegment);

          if (waitingStationForTime == null) {
            waitingStationForTime = findFirstStationInTimetable(currentTimetable);
          }
          if (waitingStationForTime == null) {
            throw new IllegalStateException(
                "Cannot determine waiting station for train " + train.getId());
          }

          // Aplicar o delay ao timetable (sempre via estação)
          currentTimetable = adjuster.applyDelayFromStation(
              currentTimetable,
              waitingStationForTime,
              delay
          );

          // 3) Decisão lógica: siding tem prioridade
          Station decisionStation;
          Siding decisionSiding;

          if (chosenSiding != null) {
            decisionStation = null;
            decisionSiding = chosenSiding;
          } else {
            decisionStation = waitingStationForTime;
            decisionSiding = null;
          }

          decisions.add(
              new ConflictResolutionDecision(
                  earliest,
                  train,
                  decisionStation,
                  decisionSiding,
                  delay,
                  null
              )
          );
        }
      }
    }

    // Conflitos finais após resolução
    List<SegmentConflict> remaining =
        conflictDetector.detectConflicts(finalTimetables);
    if (!remaining.isEmpty()) {
      throw new IllegalStateException("Conflicts remain after resolution.");
    }

    return new ConflictResolutionResult(finalTimetables,
        allOriginalConflicts,
        decisions);
  }

  // -------- helpers privados --------

  private boolean containsConflict(List<SegmentConflict> list, SegmentConflict conf) {
    int i;
    for (i = 0; i < list.size(); i++) {
      SegmentConflict existing = list.get(i);
      if (sameConflict(existing, conf)) {
        return true;
      }
    }
    return false;
  }

  private boolean sameConflict(SegmentConflict a, SegmentConflict b) {
    return a.getTrain1().getId() == b.getTrain1().getId()
        && a.getTrain2().getId() == b.getTrain2().getId()
        && a.getSegment().getId() == b.getSegment().getId()
        && a.getConflictStart().equals(b.getConflictStart())
        && a.getConflictEnd().equals(b.getConflictEnd());
  }

  private SegmentConflict findEarliestConflict(List<SegmentConflict> conflicts) {
    SegmentConflict earliest = conflicts.get(0);
    int i;
    for (i = 1; i < conflicts.size(); i++) {
      SegmentConflict c = conflicts.get(i);
      if (c.getConflictStart().isBefore(earliest.getConflictStart())) {
        earliest = c;
      }
    }
    return earliest;
  }

  /**
   * Finds the last station before the train enters the given line segment.
   */
  private Station findStationBeforeSegment(FullTimetable timetable,
      transport.domain.infrastructure.LineSegment segment,
      LocalDateTime segmentStartTime) {
    List<StationTimetableEntry> stations = timetable.getStationEntries();
    Station candidate = null;
    LocalDateTime candidateDep = null;

    int i;
    for (i = 0; i < stations.size(); i++) {
      StationTimetableEntry s = stations.get(i);
      LocalDateTime dep = s.getDepartureTime();
      if (dep == null) {
        continue;
      }
      if (dep.isBefore(segmentStartTime)) {
        if (candidateDep == null || dep.isAfter(candidateDep)) {
          candidate = s.getStation();
          candidateDep = dep;
        }
      }
    }

    return candidate;
  }

  private double computeTrainLengthMeters(Train train) {
    double length = 0.0;
    int i;

    List<Locomotive> locos = train.getLocomotives();
    for (i = 0; i < locos.size(); i++) {
      Locomotive loco = locos.get(i);
      if (loco.getModel() != null) {
        length += loco.getModel().getLengthMeters();
      }
    }

    List<Wagon> wagons = train.getWagons();
    for (i = 0; i < wagons.size(); i++) {
      Wagon w = wagons.get(i);
      if (w.getModel() != null) {
        length += (w.getModel().getLengthMm() / 1000.0);
      }
    }

    return length;
  }

  private Siding findCompatibleSidingForConflict(SegmentConflict conflict,
      Train train) {

    double trainLength = computeTrainLengthMeters(train);
    long segmentId = conflict.getSegment().getId();

    Siding siding = db.findSidingByLineSegmentId(segmentId);

    if (siding != null && siding.getLengthMeters() >= trainLength) {
      return siding;
    }

    return null;
  }

  private Station findFirstStationInTimetable(FullTimetable timetable) {
    List<StationTimetableEntry> stations = timetable.getStationEntries();
    if (stations == null || stations.isEmpty()) {
      return null;
    }
    return stations.get(0).getStation();
  }
}
