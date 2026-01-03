package transport.dto;

public final class LineSegmentDto {

  private final long segmentId;
  private final long railLineId;
  private final int sequenceOrder;

  // ✅ endpoints lógicos da RailLine (origin/destination)
  private final long fromFacilityId;
  private final long toFacilityId;

  private final double lengthMeters;
  private final double maxSpeedKmh;
  private final double maxWeightTons;
  private final boolean electrified;
  private final int numTracks;
  private final double sidingLengthMeters;
  private final Double sidingPosition; // nullable

  public LineSegmentDto(
      long segmentId,
      long railLineId,
      int sequenceOrder,
      long fromFacilityId,
      long toFacilityId,
      double lengthMeters,
      double maxSpeedKmh,
      double maxWeightTons,
      boolean electrified,
      int numTracks,
      double sidingLengthMeters,
      Double sidingPosition
  ) {
    this.segmentId = segmentId;
    this.railLineId = railLineId;
    this.sequenceOrder = sequenceOrder;
    this.fromFacilityId = fromFacilityId;
    this.toFacilityId = toFacilityId;
    this.lengthMeters = lengthMeters;
    this.maxSpeedKmh = maxSpeedKmh;
    this.maxWeightTons = maxWeightTons;
    this.electrified = electrified;
    this.numTracks = numTracks;
    this.sidingLengthMeters = sidingLengthMeters;
    this.sidingPosition = sidingPosition;
  }

  public long getSegmentId() { return segmentId; }
  public long getRailLineId() { return railLineId; }
  public int getSequenceOrder() { return sequenceOrder; }

  public long getFromFacilityId() { return fromFacilityId; }
  public long getToFacilityId() { return toFacilityId; }

  public double getLengthMeters() { return lengthMeters; }
  public double getMaxSpeedKmh() { return maxSpeedKmh; }
  public double getMaxWeightTons() { return maxWeightTons; }
  public boolean isElectrified() { return electrified; }
  public int getNumTracks() { return numTracks; }
  public double getSidingLengthMeters() { return sidingLengthMeters; }
  public Double getSidingPosition() { return sidingPosition; }
}
