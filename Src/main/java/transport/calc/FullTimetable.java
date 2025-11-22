package transport.calc;

import java.util.Collections;
import java.util.List;

/**
 * Aggregates both segment-level and station-level timetable information.
 */
public class FullTimetable {

  private final List<SegmentTimetableEntry> segmentEntries;
  private final List<StationTimetableEntry> stationEntries;

  public FullTimetable(List<SegmentTimetableEntry> segmentEntries,
      List<StationTimetableEntry> stationEntries) {
    this.segmentEntries = segmentEntries;
    this.stationEntries = stationEntries;
  }

  public List<SegmentTimetableEntry> getSegmentEntries() {
    return Collections.unmodifiableList(segmentEntries);
  }

  public List<StationTimetableEntry> getStationEntries() {
    return Collections.unmodifiableList(stationEntries);
  }
}
