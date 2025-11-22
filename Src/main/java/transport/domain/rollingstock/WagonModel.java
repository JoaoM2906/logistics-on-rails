
package transport.domain.rollingstock;
import transport.domain.companies.Company;

public class WagonModel {

  private final long id;
  private final WagonType type;
  private final Company maker;
  private final String modelName;
  private final double payloadTons;
  private final double volumeM3;
  private final double tareTons;
  private final double widthMm;
  private final double lengthMm;
  private final double heightMm;
  private final double maxSpeedKmH;
  private final int bogieCount;
  private final String bogieLayout;

  public WagonModel(long id,
      WagonType type,
      Company maker,
      String modelName,
      double payloadTons,
      double volumeM3,
      double tareTons,
      double widthMm,
      double lengthMm,
      double heightMm,
      double maxSpeedKmH,
      int bogieCount,
      String bogieLayout) {
    this.id = id;
    this.type = type;
    this.maker = maker;
    this.modelName = modelName;
    this.payloadTons = payloadTons;
    this.volumeM3 = volumeM3;
    this.tareTons = tareTons;
    this.widthMm = widthMm;
    this.lengthMm = lengthMm;
    this.heightMm = heightMm;
    this.maxSpeedKmH = maxSpeedKmH;
    this.bogieCount = bogieCount;
    this.bogieLayout = bogieLayout;
  }

  public long getId() {
    return id;
  }

  public WagonType getType() {
    return type;
  }

  public Company getMaker() {
    return maker;
  }

  public String getModelName() {
    return modelName;
  }

  public double getPayloadTons() {
    return payloadTons;
  }

  public double getVolumeM3() {
    return volumeM3;
  }

  public double getTareTons() {
    return tareTons;
  }

  public double getWidthMm() {
    return widthMm;
  }

  public double getLengthMm() {
    return lengthMm;
  }

  public double getHeightMm() {
    return heightMm;
  }

  public double getMaxSpeedKmH() {
    return maxSpeedKmH;
  }

  public int getBogieCount() {
    return bogieCount;
  }

  public String getBogieLayout() {
    return bogieLayout;
  }
}
