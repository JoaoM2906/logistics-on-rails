package transport.domain.companies;

/**
 * Company participating in the rail system. In the DB, a Company can have roles:
 * - Owner (table Owner)
 * - Operator (table Operator)
 */
public class Company {

  private final long id;
  private final String vatNumber;
  private final String name;
  private final String shortName;
  private final boolean owner;
  private final boolean operator;

  public Company(long id,
      String vatNumber,
      String name,
      String shortName,
      boolean owner,
      boolean operator) {
    this.id = id;
    this.vatNumber = vatNumber;
    this.name = name;
    this.shortName = shortName;
    this.owner = owner;
    this.operator = operator;
  }

  public long getId() {
    return id;
  }

  public String getVatNumber() {
    return vatNumber;
  }

  public String getName() {
    return name;
  }

  public String getShortName() {
    return shortName;
  }

  public boolean isOwner() {
    return owner;
  }

  public boolean isOperator() {
    return operator;
  }
}
