package transport.domain.rollingstock;
import transport.domain.companies.Company;

public class Wagon {

  private final long id;
  private final Company operator;
  private final WagonModel model;
  private final String wagonNumber;
  private final int serviceYear;
  private final String cargoDescription;
  private final double cargoWeightTons;

  public Wagon(long id,
      Company operator,
      WagonModel model,
      String wagonNumber,
      int serviceYear,
      String cargoDescription,
      double cargoWeightTons) {
    this.id = id;
    this.operator = operator;
    this.model = model;
    this.wagonNumber = wagonNumber;
    this.serviceYear = serviceYear;
    this.cargoDescription = cargoDescription;
    this.cargoWeightTons = cargoWeightTons;
  }

  public long getId() {
    return id;
  }

  public Company getOperator() {
    return operator;
  }

  public WagonModel getModel() {
    return model;
  }

  public String getWagonNumber() {
    return wagonNumber;
  }

  public int getServiceYear() {
    return serviceYear;
  }

  public String getCargoDescription() {
    return cargoDescription;
  }

  public double getCargoWeightTons() {
    return cargoWeightTons;
  }
}
