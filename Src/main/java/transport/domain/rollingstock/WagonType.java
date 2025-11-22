package transport.domain.rollingstock;

public class WagonType {

  private final long id;
  private final String name;

  public WagonType(long id, String name) {
    this.id = id;
    this.name = name;
  }

  public long getId() {
    return id;
  }

  public String getName() {
    return name;
  }
}
