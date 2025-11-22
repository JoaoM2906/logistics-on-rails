
package transport.domain.rollingstock;
import transport.domain.companies.Company;


public class LocomotiveModel {

  private final long id;
  private final Company maker;
  private final LocomotiveType type;
  private final int bogieCount;
  private final String bogieConfig;
  private final double powerKw;
  private final double lengthMeters;
  private final double widthMeters;
  private final double heightMeters;
  private final double weightTons;
  private final double maxSpeedKmH;
  private final double operationalSpeedKmH;
  private final double tractionKn;

  public LocomotiveModel(long id,
      Company maker,
      LocomotiveType type,
      int bogieCount,
      String bogieConfig,
      double powerKw,
      double lengthMeters,
      double widthMeters,
      double heightMeters,
      double weightTons,
      double maxSpeedKmH,
      double operationalSpeedKmH,
      double tractionKn) {
    this.id = id;
    this.maker = maker;
    this.type = type;
    this.bogieCount = bogieCount;
    this.bogieConfig = bogieConfig;
    this.powerKw = powerKw;
    this.lengthMeters = lengthMeters;
    this.widthMeters = widthMeters;
    this.heightMeters = heightMeters;
    this.weightTons = weightTons;
    this.maxSpeedKmH = maxSpeedKmH;
    this.operationalSpeedKmH = operationalSpeedKmH;
    this.tractionKn = tractionKn;
  }

  public long getId() {
    return id;
  }

  public Company getMaker() {
    return maker;
  }

  public LocomotiveType getType() {
    return type;
  }

  public int getBogieCount() {
    return bogieCount;
  }

  public String getBogieConfig() {
    return bogieConfig;
  }

  public double getPowerKw() {
    return powerKw;
  }

  public double getLengthMeters() {
    return lengthMeters;
  }

  public double getWidthMeters() {
    return widthMeters;
  }

  public double getHeightMeters() {
    return heightMeters;
  }

  public double getWeightTons() {
    return weightTons;
  }

  public double getMaxSpeedKmH() {
    return maxSpeedKmH;
  }

  public double getOperationalSpeedKmH() {
    return operationalSpeedKmH;
  }

  public double getTractionKn() {
    return tractionKn;
  }
}
