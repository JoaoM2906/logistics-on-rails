package transport.calc;

import java.util.Collections;
import java.util.List;

/**
 * Result of running the traffic simulation:
 * - final timetables without conflicts
 * - all detected conflicts before resolution
 * - decisions taken to resolve them
 */
public class ConflictResolutionResult {

  private final List<FullTimetable> finalTimetables;
  private final List<SegmentConflict> originalConflicts;
  private final List<ConflictResolutionDecision> decisions;

  public ConflictResolutionResult(List<FullTimetable> finalTimetables,
      List<SegmentConflict> originalConflicts,
      List<ConflictResolutionDecision> decisions) {
    this.finalTimetables = finalTimetables;
    this.originalConflicts = originalConflicts;
    this.decisions = decisions;
  }

  public List<FullTimetable> getFinalTimetables() {
    return Collections.unmodifiableList(finalTimetables);
  }

  public List<SegmentConflict> getOriginalConflicts() {
    return Collections.unmodifiableList(originalConflicts);
  }

  public List<ConflictResolutionDecision> getDecisions() {
    return Collections.unmodifiableList(decisions);
  }
}
