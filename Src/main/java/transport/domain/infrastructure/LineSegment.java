
package transport.domain.infrastructure;

import transport.domain.companies.Company;

/**
 * Physical segment belonging to a rail line, with max weight/speed constraints.
 */
public class LineSegment {

  private final long id;
  private final Company ownerCompany;
  private final TrackType trackType;
  private final RailLine railLine;
  private final boolean electrified;
  private final double maxWeightTons;
  private final double maxSpeedKmH;
  private final double lengthMeters;
  private final int orderInLine;

  public LineSegment(long id,
      Company ownerCompany,
      TrackType trackType,
      RailLine railLine,
      boolean electrified,
      double maxWeightTons,
      double maxSpeedKmH,
      double lengthMeters,
      int orderInLine) {
    this.id = id;
    this.ownerCompany = ownerCompany;
    this.trackType = trackType;
    this.railLine = railLine;
    this.electrified = electrified;
    this.maxWeightTons = maxWeightTons;
    this.maxSpeedKmH = maxSpeedKmH;
    this.lengthMeters = lengthMeters;
    this.orderInLine = orderInLine;
  }

  public long getId() {
    return id;
  }

  public Company getOwnerCompany() {
    return ownerCompany;
  }

  public TrackType getTrackType() {
    return trackType;
  }

  public RailLine getRailLine() {
    return railLine;
  }

  public boolean isElectrified() {
    return electrified;
  }

  public double getMaxWeightTons() {
    return maxWeightTons;
  }

  public double getMaxSpeedKmH() {
    return maxSpeedKmH;
  }

  public double getLengthMeters() {
    return lengthMeters;
  }

  public int getOrderInLine() {
    return orderInLine;
  }
}
