package transport.calc;

import java.time.LocalDateTime;

import transport.domain.infrastructure.LineSegment;
import transport.domain.operations.Train;

/**
 * Represents a conflict where two trains occupy the same single-track
 * line segment in overlapping time intervals.
 */
public class SegmentConflict {

  private final Train train1;
  private final Train train2;
  private final LineSegment segment;
  private final LocalDateTime conflictStart;
  private final LocalDateTime conflictEnd;
  private final SegmentTimetableEntry entry1;
  private final SegmentTimetableEntry entry2;

  public SegmentConflict(Train train1,
      Train train2,
      LineSegment segment,
      LocalDateTime conflictStart,
      LocalDateTime conflictEnd,
      SegmentTimetableEntry entry1,
      SegmentTimetableEntry entry2) {
    this.train1 = train1;
    this.train2 = train2;
    this.segment = segment;
    this.conflictStart = conflictStart;
    this.conflictEnd = conflictEnd;
    this.entry1 = entry1;
    this.entry2 = entry2;
  }

  public Train getTrain1() {
    return train1;
  }

  public Train getTrain2() {
    return train2;
  }

  public LineSegment getSegment() {
    return segment;
  }

  public LocalDateTime getConflictStart() {
    return conflictStart;
  }

  public LocalDateTime getConflictEnd() {
    return conflictEnd;
  }

  public SegmentTimetableEntry getEntry1() {
    return entry1;
  }

  public SegmentTimetableEntry getEntry2() {
    return entry2;
  }
}
