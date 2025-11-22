package transport.domain.infrastructure;

public class Station {

  private final long id;
  private final StationType type;
  private final String name;
  private final String address;
  private final double latitude;
  private final double longitude;
  private final boolean allowLoading;
  private final boolean allowSorting;
  private final boolean allowAssembling;

  public Station(long id,
      StationType type,
      String name,
      String address,
      double latitude,
      double longitude,
      boolean allowLoading,
      boolean allowSorting,
      boolean allowAssembling) {
    this.id = id;
    this.type = type;
    this.name = name;
    this.address = address;
    this.latitude = latitude;
    this.longitude = longitude;
    this.allowLoading = allowLoading;
    this.allowSorting = allowSorting;
    this.allowAssembling = allowAssembling;
  }

  public long getId() {
    return id;
  }

  public StationType getType() {
    return type;
  }

  public String getName() {
    return name;
  }

  public String getAddress() {
    return address;
  }

  public double getLatitude() {
    return latitude;
  }

  public double getLongitude() {
    return longitude;
  }

  public boolean isAllowLoading() {
    return allowLoading;
  }

  public boolean isAllowSorting() {
    return allowSorting;
  }

  public boolean isAllowAssembling() {
    return allowAssembling;
  }
}
