package transport.domain.companies;

/**
 * Indica um fabricante de modelos de locomotivas e wagons.
 */
public class Maker {

  private final long id;
  private final String name;
  private final String shortName;

  public Maker(long id, String name, String shortName) {
    this.id = id;
    this.name = name;
    this.shortName = shortName;
  }

  public long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getShortName() {
    return shortName;
  }
}
