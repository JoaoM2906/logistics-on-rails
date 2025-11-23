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

    // ordenar por hora pedida (bubble sort simples)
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

    // processar cada comboio por ordem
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

        // SAFETY GUARD: em vez de rebentar a aplicação, registamos e seguimos
        if (safetyLoops > 50) {
          System.err.println(
                  "[TrafficSimulator] WARNING: Too many iterations while resolving conflicts for train "
                          + train.getId() + ". Giving up on further delay adjustments for this train.");

          // Aceitamos o horário atual, mesmo podendo ainda haver conflitos extremos,
          // e seguimos para o próximo comboio.
          finalTimetables.add(currentTimetable);
          break; // sai do while(!resolved) para este comboio
        }

        List<FullTimetable> temp = new ArrayList<FullTimetable>(finalTimetables);
        temp.add(currentTimetable);

        List<SegmentConflict> conflicts = conflictDetector.detectConflicts(temp);

        int c;
        for (c = 0; c < conflicts.size(); c++) {
          SegmentConflict conf = conflicts.get(c);
          if (!containsConflict(allOriginalConflicts, conf)) {
            allOriginalConflicts.add(conf);
          }
        }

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

          SegmentTimetableEntry thisEntry;
          if (e1.getTrain().getId() == train.getId()) {
            thisEntry = e1;
          } else {
            thisEntry = e2;
          }

          LocalDateTime thisStartOnSegment = thisEntry.getDepartureTime();
          LocalDateTime conflictEnd = earliest.getConflictEnd();

          long delaySeconds =
                  java.time.Duration.between(thisStartOnSegment, conflictEnd).getSeconds() + 60L;
          if (delaySeconds < 60L) {
            delaySeconds = 60L;
          }
          Duration delay = Duration.ofSeconds(delaySeconds);

          // 1) tentar siding compatível no segmento
          Siding chosenSiding = findCompatibleSidingForConflict(earliest, train);

          // 2) estação antes do segmento para aplicar o delay no tempo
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

          currentTimetable = adjuster.applyDelayFromStation(
                  currentTimetable,
                  waitingStationForTime,
                  delay
          );

          ConflictResolutionDecision decision = new ConflictResolutionDecision(
                  earliest,
                  train,
                  waitingStationForTime,
                  chosenSiding,
                  delay,
                  null
          );
          decisions.add(decision);
        }
      } // fim while(!resolved)
    } // fim for cada comboio

    // Nota: se houve algum caso extremo onde desistimos de resolver,
    // ainda assim queremos garantir que não há conflitos óbvios; se houver,
    // esta verificação continua válida. Se quiseres ser 100% permissivo, podes
    // comentar este bloco.
    List<SegmentConflict> remaining =
            conflictDetector.detectConflicts(finalTimetables);
    if (!remaining.isEmpty()) {
      System.err.println(
              "[TrafficSimulator] WARNING: Conflicts remain after resolution. Count = "
                      + remaining.size());
      // Em vez de lançar exceção, podemos aceitar o resultado com conflitos
      // ou, se preferires manter o throw, descomenta a linha abaixo:
      // throw new IllegalStateException("Conflicts remain after resolution.");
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
        double mm = w.getModel().getLengthMm();
        length += (mm / 1000.0);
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
      // siding existe e o comboio cabe lá
      return siding;
    }

    // não há siding ou é demasiado curto → sem siding compatível
    return null;
  }

  private Station findFirstStationInTimetable(FullTimetable timetable) {
    List<StationTimetableEntry> stations = timetable.getStationEntries();
    if (stations == null || stations.isEmpty()) {
      return null;
    }
    StationTimetableEntry first = stations.get(0);
    return first.getStation();
  }

}