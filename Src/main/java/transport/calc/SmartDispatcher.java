package transport.calc;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import transport.calc.model.PhysicalSegment;

public final class SmartDispatcher {

  private SmartDispatcher() {
  }

  // Weights (relative)
  private static final double WEIGHT_SERVICE = 50.0;
  private static final double WEIGHT_SPEED = 0.5;
  private static final double WEIGHT_TIME = 0.5;

  public enum ServicePriority {
    FREIGHT(1),
    PASSENGER(2),
    EMERGENCY(3);

    private final int level;

    ServicePriority(int level) {
      this.level = level;
    }

    public int level() {
      return level;
    }
  }

  public static final class DispatchRequest {

    private final int trainId;
    private final List<PhysicalSegment> path;
    private final LocalDateTime plannedDeparture;
    private final ServicePriority priority;
    private final double maxSpeedKmh;
    private final double score;

    public DispatchRequest(int trainId,
        List<PhysicalSegment> path,
        LocalDateTime plannedDeparture,
        ServicePriority priority,
        double maxSpeedKmh) {

      if (trainId <= 0) {
        throw new IllegalArgumentException("trainId must be positive");
      }
      this.path = List.copyOf(Objects.requireNonNull(path, "path must not be null"));
      this.plannedDeparture = Objects.requireNonNull(plannedDeparture,
          "plannedDeparture must not be null");
      this.priority = Objects.requireNonNull(priority, "priority must not be null");
      if (maxSpeedKmh <= 0) {
        throw new IllegalArgumentException("maxSpeedKmh must be positive");
      }

      this.trainId = trainId;
      this.maxSpeedKmh = maxSpeedKmh;
      this.score = computeScore(priority, maxSpeedKmh, plannedDeparture);
    }

    private static double computeScore(ServicePriority priority, double maxSpeedKmh,
        LocalDateTime departure) {
      double scoreService = priority.level() * WEIGHT_SERVICE;
      double scoreSpeed = maxSpeedKmh * WEIGHT_SPEED;

      long minutesFromMidnight = departure.getHour() * 60L + departure.getMinute();
      double scoreTime = (24 * 60 - minutesFromMidnight) * WEIGHT_TIME;

      return scoreService + scoreSpeed + scoreTime;
    }

    public int getTrainId() {
      return trainId;
    }

    public List<PhysicalSegment> getPath() {
      return path;
    }

    public LocalDateTime getPlannedDeparture() {
      return plannedDeparture;
    }

    public ServicePriority getPriority() {
      return priority;
    }

    public double getMaxSpeedKmh() {
      return maxSpeedKmh;
    }

    public double getScore() {
      return score;
    }
  }

  public static void sortByHighestScoreFirst(List<DispatchRequest> requests) {
    Objects.requireNonNull(requests, "requests must not be null");

    Comparator<DispatchRequest> byScoreDesc =
        Comparator.comparingDouble(DispatchRequest::getScore).reversed();

    Comparator<DispatchRequest> byDepartureAsc =
        Comparator.comparing(DispatchRequest::getPlannedDeparture);

    Comparator<DispatchRequest> byPriorityDesc =
        Comparator.comparingInt((DispatchRequest r) -> r.getPriority().level()).reversed();

    Comparator<DispatchRequest> bySpeedDesc =
        Comparator.comparingDouble(DispatchRequest::getMaxSpeedKmh).reversed();

    Comparator<DispatchRequest> byTrainIdAsc =
        Comparator.comparingInt(DispatchRequest::getTrainId);

    requests.sort(
        byScoreDesc
            .thenComparing(byDepartureAsc)
            .thenComparing(byPriorityDesc)
            .thenComparing(bySpeedDesc)
            .thenComparing(byTrainIdAsc)
    );
  }

}

