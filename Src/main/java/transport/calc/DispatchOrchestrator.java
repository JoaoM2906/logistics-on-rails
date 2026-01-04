package transport.calc;

import transport.calc.SmartDispatcher.DispatchRequest;
import transport.calc.SmartDispatcher.ServicePriority;
import transport.calc.model.PhysicalSegment;
import transport.domain.TrainPhysicsData;
import transport.domain.TrainRepository;
import transport.domain.TrainSchedule;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class DispatchOrchestrator {
  private static final int DISPATCH_WINDOW_MINUTES = 15;
  public static final class TrainDispatchInput {
    private final int trainId;
    private final long routeId; // used if manualPath is null/empty
    private final LocalDateTime plannedDeparture;
    private final ServicePriority priority;
    private final List<PhysicalSegment> manualPath; // nullable


    public TrainDispatchInput(int trainId,
        long routeId,
        LocalDateTime plannedDeparture,
        ServicePriority priority,
        List<PhysicalSegment> manualPath) {

      if (trainId <= 0) throw new IllegalArgumentException("trainId must be positive");
      if (routeId <= 0) throw new IllegalArgumentException("routeId must be positive");

      this.trainId = trainId;
      this.routeId = routeId;
      this.plannedDeparture = Objects.requireNonNull(plannedDeparture, "plannedDeparture must not be null");
      this.priority = Objects.requireNonNull(priority, "priority must not be null");
      this.manualPath = (manualPath == null) ? null : List.copyOf(manualPath);
    }

    public int getTrainId() { return trainId; }
    public long getRouteId() { return routeId; }
    public LocalDateTime getPlannedDeparture() { return plannedDeparture; }
    public ServicePriority getPriority() { return priority; }
    public List<PhysicalSegment> getManualPath() { return manualPath; }


  }

  private final RoutePlannerService routePlannerService;
  private final TrafficScheduler trafficScheduler;
  private final TrainRepository trainRepository;

  // optional debug output
  private final boolean debug;

  public DispatchOrchestrator(RoutePlannerService routePlannerService,
      TrafficScheduler trafficScheduler,
      TrainRepository trainRepository) {
    this(routePlannerService, trafficScheduler, trainRepository, false);
  }

  public DispatchOrchestrator(RoutePlannerService routePlannerService,
      TrafficScheduler trafficScheduler,
      TrainRepository trainRepository,
      boolean debug) {
    this.routePlannerService = Objects.requireNonNull(routePlannerService, "routePlannerService must not be null");
    this.trafficScheduler = Objects.requireNonNull(trafficScheduler, "trafficScheduler must not be null");
    this.trainRepository = Objects.requireNonNull(trainRepository, "trainRepository must not be null");
    this.debug = debug;
  }

  /**
   * Product behavior:
   * 1) Resolve each train effective path: manual (if present) else automatic via PL/SQL route planner
   * 2) Compute each train score (service + speed + time)
   * 3) Sort by highest score
   * 4) Schedule in that order (reservations applied)
   */
  public List<TrainSchedule> dispatchTrains(List<TrainDispatchInput> inputs) throws SQLException {
    Objects.requireNonNull(inputs, "inputs must not be null");
    if (inputs.isEmpty()) return List.of();

    List<DispatchRequest> requests = new ArrayList<>();

    for (int i = 0; i < inputs.size(); i++) {
      TrainDispatchInput in = inputs.get(i);

      List<PhysicalSegment> path = resolvePath(in); // may call DB via PL/SQL
      TrainPhysicsData data = trainRepository.getTrainPhysicsData(in.getTrainId()); // DB
      double maxSpeedKmh = resolveTrainMaxSpeedKmh(in.getTrainId(), data);

      DispatchRequest req = new DispatchRequest(
          in.getTrainId(),
          path,
          in.getPlannedDeparture(),
          in.getPriority(),
          maxSpeedKmh
      );

      if (debug) {
        System.out.printf(
            "[DISPATCH INPUT] train=%d priority=%s depart=%s maxSpeed=%.0f pathSize=%d score=%.2f%n",
            in.getTrainId(),
            in.getPriority(),
            in.getPlannedDeparture(),
            maxSpeedKmh,
            path.size(),
            req.getScore()
        );

        if (data != null) {
          System.out.printf(
              "  PHYSICS: mass=%.1f tons power=%.0f kW max=%.0f km/h%n",
              data.getTotalMassTons(),
              data.getTotalPowerKw(),
              data.getMaxPhysicalSpeedKmh()
          );
        } else {
          System.out.println("  PHYSICS: <missing> using fallback maxSpeed");
        }
      }

      requests.add(req);
    }

    // sort by score desc + tie breakers (in SmartDispatcher)
    sortByTimeWindowThenScore(requests);

    if (debug) {
      System.out.println("=== DISPATCH ORDER (after scoring) ===");
      for (int i = 0; i < requests.size(); i++) {
        DispatchRequest r = requests.get(i);
        System.out.printf(
            "  #%d train=%d priority=%s depart=%s maxSpeed=%.0f pathSize=%d score=%.2f%n",
            (i + 1),
            r.getTrainId(),
            r.getPriority(),
            r.getPlannedDeparture(),
            r.getMaxSpeedKmh(),
            r.getPath().size(),
            r.getScore()
        );
      }
    }

    // schedule in that order
    List<TrainSchedule> schedules = new ArrayList<>();

    for (int i = 0; i < requests.size(); i++) {
      DispatchRequest req = requests.get(i);

      TrainSchedule schedule = trafficScheduler.scheduleTrain(
          req.getTrainId(),
          req.getPath(),
          req.getPlannedDeparture()
      );

      schedules.add(schedule);
    }

    return List.copyOf(schedules);
  }


  private List<PhysicalSegment> resolvePath(TrainDispatchInput in) throws SQLException {
    List<PhysicalSegment> manual = in.getManualPath();
    if (manual != null && !manual.isEmpty()) {
      return manual;
    }
    return routePlannerService.buildPhysicalPath(in.getRouteId());
  }

  private double resolveTrainMaxSpeedKmh(int trainId, TrainPhysicsData data) {
    if (data == null) {
      // allow dispatch even if DB has missing composition
      // (choose a conservative but non-zero speed)
      return 60.0;
    }
    double v = data.getMaxPhysicalSpeedKmh();
    if (v <= 0.0) {
      // still defensive
      return 60.0;
    }
    return v;
  }
  private static void sortByTimeWindowThenScore(List<DispatchRequest> requests) {
    requests.sort(
        java.util.Comparator
            // 1) Primeiro: por plannedDeparture (mais cedo primeiro)
            .comparing(DispatchRequest::getPlannedDeparture)

            // 2) Agrupa por janelas (15 min) para permitir “prioridade manda” só quando faz sentido
            //    Ex: 08:00–08:14 = bucket A | 08:15–08:29 = bucket B
            .thenComparingInt(r -> toTimeBucket(r.getPlannedDeparture(), DISPATCH_WINDOW_MINUTES ))

            // 3) Dentro do mesmo bucket: score maior primeiro
            .thenComparing(java.util.Comparator.comparingDouble(DispatchRequest::getScore).reversed())
    );
  }

  private static int toTimeBucket(LocalDateTime t, int windowMinutes) {
    int minutesFromMidnight = t.getHour() * 60 + t.getMinute();
    return minutesFromMidnight / windowMinutes;
  }

}
