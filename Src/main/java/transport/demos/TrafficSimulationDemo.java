package transport.demos;

import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import transport.calc.ConflictResolutionDecision;
import transport.calc.ConflictResolutionResult;
import transport.calc.FullTimetable;
import transport.calc.SegmentConflict;
import transport.calc.SegmentTimetableEntry;
import transport.calc.StationTimetableEntry;
import transport.calc.TrafficSimulator;
import transport.calc.TrainStartRequest;
import transport.domain.infrastructure.Siding;
import transport.domain.memory.MemoryDb;
import transport.domain.operations.Train;

public class TrafficSimulationDemo {

  private static final DateTimeFormatter TS_FMT =
      DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

  public static void main(String[] args) {
    MemoryDb db = MemoryDb.getInstance();

    // Usa os mesmos comboios dos teus outros demos
    Train train1 = db.findTrainById(5421L); // Rota do Douro
    Train train2 = db.findTrainById(5435L); // Rota do Minho

    if (train1 == null || train2 == null) {
      System.err.println("Train 5421 or 5435 not found in MemoryDb.");
      return;
    }

    // Cenário "siding case" – ajusta se quiseres
    LocalDateTime start1 = LocalDateTime.of(2025, Month.NOVEMBER, 21, 8, 0);
    LocalDateTime start2 = LocalDateTime.of(2025, Month.NOVEMBER, 21, 9, 4);

    System.out.println("=== TRAFFIC SIMULATION DEMO (SIDING PRIORITY) ===");
    System.out.println("Train " + train1.getId() + " starts at " + TS_FMT.format(start1));
    System.out.println("Train " + train2.getId() + " starts at " + TS_FMT.format(start2));
    System.out.println();

    List<TrainStartRequest> requests = new ArrayList<TrainStartRequest>();
    requests.add(new TrainStartRequest(train1, start1));
    requests.add(new TrainStartRequest(train2, start2));

    TrafficSimulator simulator = new TrafficSimulator();
    ConflictResolutionResult result = simulator.simulate(requests);

    // -----------------------------------------------------------------------
    // 1) Conflitos originais
    // -----------------------------------------------------------------------
    System.out.println("=== ORIGINAL CONFLICTS DETECTED ===");
    List<SegmentConflict> conflicts = result.getOriginalConflicts();
    if (conflicts.isEmpty()) {
      System.out.println("No conflicts detected.");
    } else {
      int i;
      for (i = 0; i < conflicts.size(); i++) {
        SegmentConflict c = conflicts.get(i);
        System.out.println("#" + (i + 1)
            + " | trains " + c.getTrain1().getId()
            + " & " + c.getTrain2().getId()
            + " | segment " + c.getSegment().getId()
            + " | window " + TS_FMT.format(c.getConflictStart())
            + " -> " + TS_FMT.format(c.getConflictEnd()));
      }
    }
    System.out.println();

    // -----------------------------------------------------------------------
    // 2) Decisões de resolução (com prioridade a siding)
    // -----------------------------------------------------------------------
    System.out.println("=== RESOLUTION DECISIONS ===");
    List<ConflictResolutionDecision> decisions = result.getDecisions();
    if (decisions.isEmpty()) {
      System.out.println("No decisions taken (no conflicts).");
    } else {
      int i;
      for (i = 0; i < decisions.size(); i++) {
        ConflictResolutionDecision d = decisions.get(i);
        long delayedTrainId = d.getDelayedTrain().getId();
        long delayMinutes = d.getDelay().toMinutes();

        Siding siding = d.getWaitingSiding();

        if (siding != null) {
          System.out.println("#" + (i + 1)
              + " | train " + delayedTrainId
              + " waits at SIDING on segment " + siding.getLineSegment().getId()
              + " (pos=" + siding.getPositionMeters() + " m"
              + ", length=" + siding.getLengthMeters() + " m)"
              + " | delay=" + delayMinutes + " min");
        } else if (d.getWaitingStation() != null) {
          System.out.println("#" + (i + 1)
              + " | train " + delayedTrainId
              + " waits at STATION " + d.getWaitingStation().getName()
              + " | delay=" + delayMinutes + " min");
        } else {
          System.out.println("#" + (i + 1)
              + " | train " + delayedTrainId
              + " has delay of " + delayMinutes
              + " min (no explicit waiting location)");
        }
      }
    }
    System.out.println();

    // -----------------------------------------------------------------------
    // 3) Timetables finais, sem conflitos
    // -----------------------------------------------------------------------
    System.out.println("=== FINAL TIMETABLES (CONFLICT-FREE) ===");
    List<FullTimetable> finalTts = result.getFinalTimetables();

    int t;
    for (t = 0; t < finalTts.size(); t++) {
      FullTimetable tt = finalTts.get(t);
      // descobrir qual o comboio deste timetable (via primeiro segmento)
      Long ttTrainId = null;
      if (!tt.getSegmentEntries().isEmpty()) {
        ttTrainId = tt.getSegmentEntries().get(0).getTrain().getId();
      }

      Train ttTrain = null;
      if (ttTrainId != null) {
        ttTrain = db.findTrainById(ttTrainId);
      }

      String headerName = (ttTrain != null)
          ? ("Train " + ttTrain.getId() + " operated by " +
          (ttTrain.getOperator() != null ? ttTrain.getOperator().getName() : "?") +
          " on route " +
          (ttTrain.getRoute() != null ? ttTrain.getRoute().getName() : "?"))
          : "Unknown train";

      System.out.println();
      System.out.println(headerName);

      // --- Segment timetable ---
      System.out.println("--- Segment timetable ---");
      List<SegmentTimetableEntry> segs = tt.getSegmentEntries();
      int i;
      for (i = 0; i < segs.size(); i++) {
        SegmentTimetableEntry e = segs.get(i);
        long travelMin = e.getTravelTime().toMinutes();

        System.out.println("#" + e.getSequenceNumber()
            + " | " + (e.getFromStation() != null ? e.getFromStation().getName() : "?")
            + " -> " + (e.getToStation() != null ? e.getToStation().getName() : "?")
            + " | dep=" + TS_FMT.format(e.getDepartureTime())
            + " | arr=" + TS_FMT.format(e.getArrivalTime())
            + " | dist=" + String.format("%.2f", e.getDistanceMeters() / 1000.0) + " km"
            + " | speed=" + Math.round(e.getEffectiveSpeedKmH()) + " km/h"
            + " | travel=" + travelMin + " min");
      }

      // --- Station timetable ---
      System.out.println("--- Station timetable ---");
      List<StationTimetableEntry> sts = tt.getStationEntries();
      for (i = 0; i < sts.size(); i++) {
        StationTimetableEntry s = sts.get(i);
        String arr = (s.getArrivalTime() != null) ? TS_FMT.format(s.getArrivalTime()) : "-";
        String dep = (s.getDepartureTime() != null) ? TS_FMT.format(s.getDepartureTime()) : "-";
        long dwellMin = s.getDwellTime() != null ? s.getDwellTime().toMinutes() : 0L;

        System.out.println("#" + s.getSequenceNumber()
            + " | " + (s.getStation() != null ? s.getStation().getName() : "?")
            + " | arr=" + arr
            + " | dep=" + dep
            + " | dwell=" + dwellMin + " min");
      }
    }
  }
}
