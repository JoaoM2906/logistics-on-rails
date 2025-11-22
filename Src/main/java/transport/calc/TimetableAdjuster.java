package transport.calc;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import transport.domain.infrastructure.Station;

/**
 * Utility to apply a delay to a timetable starting from a given station:
 * - all segments after the station's departure are shifted by the delay
 * - station dwell times are updated accordingly
 */
public class TimetableAdjuster {

  public FullTimetable applyDelayFromStation(FullTimetable timetable,
      Station station,
      Duration delay) {
    if (timetable == null) {
      throw new IllegalArgumentException("timetable must not be null");
    }
    if (station == null) {
      throw new IllegalArgumentException("station must not be null");
    }
    if (delay == null || delay.isNegative() || delay.isZero()) {
      return timetable;
    }

    List<SegmentTimetableEntry> originalSegments = timetable.getSegmentEntries();
    List<StationTimetableEntry> originalStations = timetable.getStationEntries();

    LocalDateTime pivot = null;
    int stationIndex = -1;

    int i;
    for (i = 0; i < originalStations.size(); i++) {
      StationTimetableEntry s = originalStations.get(i);
      if (s.getStation() != null && s.getStation().getId() == station.getId()) {
        if (s.getDepartureTime() != null) {
          pivot = s.getDepartureTime();
        } else if (s.getArrivalTime() != null) {
          pivot = s.getArrivalTime();
        }
        stationIndex = i;
        break;
      }
    }

    if (pivot == null && !originalSegments.isEmpty()) {
      pivot = originalSegments.get(0).getDepartureTime();
    }

    if (pivot == null) {
      return timetable;
    }

    List<SegmentTimetableEntry> newSegments =
        new ArrayList<SegmentTimetableEntry>(originalSegments.size());

    for (i = 0; i < originalSegments.size(); i++) {
      SegmentTimetableEntry e = originalSegments.get(i);
      LocalDateTime dep = e.getDepartureTime();
      LocalDateTime arr = e.getArrivalTime();

      if (dep != null && !dep.isBefore(pivot)) {
        LocalDateTime newDep = dep.plus(delay);
        LocalDateTime newArr = arr != null ? arr.plus(delay) : null;

        SegmentTimetableEntry adjusted = new SegmentTimetableEntry(
            e.getSequenceNumber(),
            e.getTrain(),
            e.getRoute(),
            e.getRailLine(),
            e.getLineSegment(),
            e.getFromStation(),
            e.getToStation(),
            e.getDistanceMeters(),
            e.getEffectiveSpeedKmH(),
            e.getTravelTime(),
            newDep,
            newArr
        );
        newSegments.add(adjusted);
      } else {
        newSegments.add(e);
      }
    }

    List<StationTimetableEntry> newStations =
        new ArrayList<StationTimetableEntry>(originalStations.size());

    for (i = 0; i < originalStations.size(); i++) {
      StationTimetableEntry s = originalStations.get(i);
      LocalDateTime arr = s.getArrivalTime();
      LocalDateTime dep = s.getDepartureTime();
      Duration dwell = s.getDwellTime();

      LocalDateTime newArr = arr;
      LocalDateTime newDep = dep;
      Duration newDwell = dwell;

      boolean isWaitingStation =
          (stationIndex == i) &&
              s.getStation() != null &&
              s.getStation().getId() == station.getId();

      if (isWaitingStation) {
        if (dep != null) {
          newDep = dep.plus(delay);
        }
        if (dwell != null) {
          newDwell = dwell.plus(delay);
        } else {
          newDwell = delay;
        }
      } else {
        if (arr != null && !arr.isBefore(pivot)) {
          newArr = arr.plus(delay);
        }
        if (dep != null && !dep.isBefore(pivot)) {
          newDep = dep.plus(delay);
        }
      }

      StationTimetableEntry adjustedStation = new StationTimetableEntry(
          s.getSequenceNumber(),
          s.getStation(),
          newArr,
          newDep,
          newDwell
      );
      newStations.add(adjustedStation);
    }

    return new FullTimetable(newSegments, newStations);
  }
}
