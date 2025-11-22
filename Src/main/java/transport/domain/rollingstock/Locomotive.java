
package transport.domain.rollingstock;
import transport.domain.companies.Company;


public class Locomotive {

  private final long id;
  private final Company operator;
  private final LocomotiveModel model;
  private final String name; // may be null
  private final int serviceYear;

  public Locomotive(long id,
      Company operator,
      LocomotiveModel model,
      String name,
      int serviceYear) {
    this.id = id;
    this.operator = operator;
    this.model = model;
    this.name = name;
    this.serviceYear = serviceYear;
  }

  public long getId() {
    return id;
  }

  public Company getOperator() {
    return operator;
  }

  public LocomotiveModel getModel() {
    return model;
  }

  public String getName() {
    return name;
  }

  public int getServiceYear() {
    return serviceYear;
  }
}
