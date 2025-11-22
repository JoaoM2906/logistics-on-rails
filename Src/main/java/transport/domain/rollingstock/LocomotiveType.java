package transport.domain.rollingstock;

public class LocomotiveType {

  private final long id;
  private final String name;

  public LocomotiveType(long id, String name) {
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
