package transport.dto;

public final class RailLineBetweenDto {
  public enum Direction { FWD, REV }

  private final long railLineId;
  private final long originFacilityId;
  private final long destinationFacilityId;
  private final String name;
  private final long gaugeId;
  private final Direction direction;

  public RailLineBetweenDto(long railLineId, long originFacilityId, long destinationFacilityId,
      String name, long gaugeId, Direction direction) {
    this.railLineId = railLineId;
    this.originFacilityId = originFacilityId;
    this.destinationFacilityId = destinationFacilityId;
    this.name = name;
    this.gaugeId = gaugeId;
    this.direction = direction;
  }

  public long getRailLineId() { return railLineId; }
  public long getOriginFacilityId() { return originFacilityId; }
  public long getDestinationFacilityId() { return destinationFacilityId; }
  public String getName() { return name; }
  public long getGaugeId() { return gaugeId; }
  public Direction getDirection() { return direction; }
}
