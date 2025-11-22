package transport.domain.infrastructure;

public class TrackType {

  private final long id;
  private final String name;
  private final int trackCount;

  public TrackType(long id, String name, int trackCount) {
    this.id = id;
    this.name = name;
    this.trackCount = trackCount;
  }

  public long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public int getTrackCount() {
    return trackCount;
  }
}
