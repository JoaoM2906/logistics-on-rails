package transport.calc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import transport.domain.infrastructure.LineSegment;
import transport.domain.infrastructure.TrackType;

/**
 * Detects conflicts where two trains occupy the same single-track
 * line segment at overlapping times.
 */
public class ConflictDetector {

  /**
   * Detects all conflicts between the given timetables.
   *
   * Only single-track segments (trackCount == 1) are considered.
   *
   * @param timetables list of timetables (one per train)
   * @return list of conflicts (may be empty)
   */
  public List<SegmentConflict> detectConflicts(List<FullTimetable> timetables) {
    List<SegmentConflict> conflicts = new ArrayList<SegmentConflict>();

    // flatten segments
    List<SegmentTimetableEntry> allEntries = new ArrayList<SegmentTimetableEntry>();
    int i;
    for (i = 0; i < timetables.size(); i++) {
      FullTimetable ft = timetables.get(i);
      List<SegmentTimetableEntry> segs = ft.getSegmentEntries();
      int j;
      for (j = 0; j < segs.size(); j++) {
        allEntries.add(segs.get(j));
      }
    }

    // pairwise compare on same single-track segment
    for (i = 0; i < allEntries.size(); i++) {
      SegmentTimetableEntry e1 = allEntries.get(i);
      LineSegment s1 = e1.getLineSegment();
      TrackType tt1 = s1.getTrackType();

      if (tt1 == null || tt1.getTrackCount() != 1) {
        continue; // only single-track
      }

      LocalDateTime aStart = e1.getDepartureTime();
      LocalDateTime aEnd = e1.getArrivalTime();

      int j;
      for (j = i + 1; j < allEntries.size(); j++) {
        SegmentTimetableEntry e2 = allEntries.get(j);

        if (e2.getLineSegment().getId() != s1.getId()) {
          continue;
        }

        if (e1.getTrain().getId() == e2.getTrain().getId()) {
          continue;
        }

        LocalDateTime bStart = e2.getDepartureTime();
        LocalDateTime bEnd = e2.getArrivalTime();

        // overlap if [aStart, aEnd) and [bStart, bEnd) intersect
        if (aStart.isBefore(bEnd) && bStart.isBefore(aEnd)) {
          LocalDateTime conflictStart =
              aStart.isAfter(bStart) ? aStart : bStart;
          LocalDateTime conflictEnd =
              aEnd.isBefore(bEnd) ? aEnd : bEnd;

          SegmentConflict conflict = new SegmentConflict(
              e1.getTrain(),
              e2.getTrain(),
              s1,
              conflictStart,
              conflictEnd,
              e1,
              e2
          );
          conflicts.add(conflict);
        }
      }
    }

    return conflicts;
  }
}
