package transport.domain.operations;

public enum TrainStatus {
  READY,
  WAITING,
  UNKNOWN;

  public static TrainStatus fromString(String dbValue) {
    if (dbValue == null) {
      return UNKNOWN;
    }
    return switch (dbValue.toLowerCase()) {
      case "ready" -> READY;
      case "waiting" -> WAITING;
      default -> UNKNOWN;
    };
  }
}
