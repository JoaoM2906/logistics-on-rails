package transport.calc.model;

public final class PhysicalSegment {

  private final long segmentId;
  private final long railLineId;
  private final int sequenceOrder;

  private final long fromFacilityId;
  private final long toFacilityId;

  private final double lengthMeters;
  private final double maxSpeedKmh;
  private final int numTracks;

  private final double sidingLengthMeters;
  private final Double sidingPosition; // nullable

  public PhysicalSegment(
      long segmentId,
      long railLineId,
      int sequenceOrder,
      long fromFacilityId,
      long toFacilityId,
      double lengthMeters,
      double maxSpeedKmh,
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
  public int getNumTracks() { return numTracks; }

  public boolean isSingleTrack() { return numTracks == 1; }

  public boolean hasSiding() { return sidingLengthMeters > 0.0; }
  public double getSidingLengthMeters() { return sidingLengthMeters; }
  public Double getSidingPosition() { return sidingPosition; }
}
