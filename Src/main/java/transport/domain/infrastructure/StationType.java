package transport.domain.infrastructure;

public class StationType {

  private final long id;
  private final String name;

  public StationType(long id, String name) {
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
