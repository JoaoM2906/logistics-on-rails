package transport.domain.operations;
import transport.domain.companies.Company;

public class Route {

  private final long id;
  private final Company operator;
  private final String name;

  public Route(long id, Company operator, String name) {
    this.id = id;
    this.operator = operator;
    this.name = name;
  }

  public long getId() {
    return id;
  }

  public Company getOperator() {
    return operator;
  }

  public String getName() {
    return name;
  }
}
