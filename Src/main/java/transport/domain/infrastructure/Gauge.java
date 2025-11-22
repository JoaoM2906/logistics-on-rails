package transport.domain.infrastructure;

public class Gauge {

  private final long id;
  private final GaugeType type;
  private final long code;
  private final long widthMm;

  public Gauge(long id, GaugeType type, long code, long widthMm) {
    this.id = id;
    this.type = type;
    this.code = code;
    this.widthMm = widthMm;
  }

  public long getId() {
    return id;
  }

  public GaugeType getType() {
    return type;
  }

  public long getCode() {
    return code;
  }

  public long getWidthMm() {
    return widthMm;
  }
}
