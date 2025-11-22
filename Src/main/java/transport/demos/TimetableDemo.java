package transport.demos;

import java.time.LocalDateTime;
import java.util.List;
import transport.calc.FullTimetable;
import transport.calc.SegmentTimetableEntry;
import transport.calc.StationTimetableEntry;
import transport.calc.TimetableService;
import transport.domain.infrastructure.Station;
import transport.domain.memory.MemoryDb;
import transport.domain.operations.Train;

/**
 * Simple console demo (no streams) that:
 * - loads a real train from MemoryDb
 * - builds a full timetable (segments + stations)
 * - prints everything to the console.
 */
public class TimetableDemo {

  public static void main(String[] args) {
    // Escolhe aqui o ID de um train que tens no bootstrap
    long trainId = 5421L;

    // Hora de partida planeada da primeira estação
    LocalDateTime start = LocalDateTime.of(2025, 11, 21, 8, 0);

    // Só para mostrar que estamos mesmo a usar dados "a sério"
    MemoryDb db = MemoryDb.getInstance();
    Train train = db.findTrainById(trainId);
    if (train == null) {
      System.out.println("Train with id " + trainId + " not found in MemoryDb.");
      return;
    }

    System.out.println("Using train " + train.getId()
        + " operated by " + train.getOperator().getShortName()
        + " on route " + (train.getRoute() != null ? train.getRoute().getName() : "<no route>"));

    TimetableService service = new TimetableService();

    FullTimetable timetable = service.buildTimetableForTrain(trainId, start);

    // -----------------------------------------------------------------------
    // 1) Segment timetable
    // -----------------------------------------------------------------------
    System.out.println();
    System.out.println("=== SEGMENT TIMETABLE ===");
    List<SegmentTimetableEntry> segmentEntries = timetable.getSegmentEntries();

    int i;
    for (i = 0; i < segmentEntries.size(); i++) {
      SegmentTimetableEntry e = segmentEntries.get(i);

      Station from = e.getFromStation();
      Station to = e.getToStation();

      String fromName = from != null ? from.getName() : "<unknown>";
      String toName = to != null ? to.getName() : "<unknown>";

      System.out.println(
          "#" + e.getSequenceNumber()
              + " | " + fromName + " -> " + toName
              + " dep=" + fmt(e.getDepartureTime())
              + " | arr=" + fmt(e.getArrivalTime())

              + " | dist=" + formatDouble(e.getDistanceMeters() / 1000.0) + " km"
              + " | speed=" + formatDouble(e.getEffectiveSpeedKmH()) + " km/h"
              + " | travel=" + e.getTravelTime().toMinutes() + " min"
      );
    }

    // -----------------------------------------------------------------------
    // 2) Station timetable
    // -----------------------------------------------------------------------
    System.out.println();
    System.out.println("=== STATION TIMETABLE ===");
    List<StationTimetableEntry> stationEntries = timetable.getStationEntries();

    for (i = 0; i < stationEntries.size(); i++) {
      StationTimetableEntry s = stationEntries.get(i);
      Station station = s.getStation();

      String name = station != null ? station.getName() : "<unknown>";

      System.out.println(
          "#" + s.getSequenceNumber()
              + " | " + name
              + " | arr=" + fmt(s.getArrivalTime())
              + " | dep=" + fmt(s.getDepartureTime())

              + " | dwell=" + s.getDwellTime().toMinutes() + " min"
      );
    }
  }

  /**
   * Pequeno helper para limitar casas decimais sem usar streams ou formatters complexos.
   */
  private static String formatDouble(double value) {
    // arredondar para 2 casas
    double scaled = Math.round(value * 100.0) / 100.0;
    return Double.toString(scaled);
  }

  private static final String[] MONTHS = {
      "Jan", "Feb", "Mar", "Apr", "May", "Jun",
      "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
  };

  private static String fmt(LocalDateTime dt) {
    if (dt == null) {
      return "-";
    }

    int day = dt.getDayOfMonth();
    int month = dt.getMonthValue();  // 1–12
    int year = dt.getYear();
    int hour = dt.getHour();
    int minute = dt.getMinute();

    return String.format("%02d-%s-%04d %02d:%02d",
        day,
        MONTHS[month - 1],
        year,
        hour,
        minute
    );
  }
}
