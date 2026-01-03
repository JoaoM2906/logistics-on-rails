package transport.app;

import transport.calc.PhysicsEngine;
import transport.calc.TrafficScheduler;
import transport.calc.DefaultRoutePlannerService;
import transport.calc.RoutePlannerService;
import transport.calc.model.PhysicalSegment;
import transport.domain.OracleSchedulerReadRepository;
import transport.domain.SchedulerReadRepository;
import transport.domain.TrainRepository;
import transport.domain.TrainSchedule;
import transport.domain.TrainPhysicsData;

import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDateTime;
import java.util.List;

public class AppTwoTrainsSchedulerTest {

  public static void main(String[] args) {
    System.out.println(">>> AppTwoTrainsSchedulerTest");

    String url = "jdbc:oracle:thin:@db.freesql.com:1521/19c_fy05s";
    String user = "SQL_1241343_SCHEMA_O7UWA";
    String pass = "NBABIA61R3!Y1Dv559A9EGUJHT6BPG";

    // Mantém route 1, já tens path size = 20
    long routeId = 1;

    // ⚠️ mete dois train IDs reais que existam na DB e tenham composição ativa
    int trainId1 = 5421;
    int trainId2 = 5435;

    // Partidas para forçar potencial conflito (2º sai logo a seguir)
    LocalDateTime dep1 = LocalDateTime.of(2025, 11, 21, 8, 0);
    LocalDateTime dep2 = LocalDateTime.of(2025, 11, 21, 8, 1);

    try (Connection conn = DriverManager.getConnection(url, user, pass)) {

      // Repo PL/SQL (rota -> stops -> railline between -> segmentos)
      SchedulerReadRepository readRepo = new OracleSchedulerReadRepository(conn);
      RoutePlannerService planner = new DefaultRoutePlannerService(readRepo);

      // Repo PL/SQL (train physics / length)
      TrainRepository trainRepo = new TrainRepository(conn);
      PhysicsEngine physicsEngine = new PhysicsEngine(trainRepo);

      // Build path físico (List<transport.domain.LineSegment>)
      List<PhysicalSegment> path = planner.buildPhysicalPath(routeId);
      System.out.println("Path size = " + path.size());

      // --- Sanity check physics (para os dois comboios) ---
      printPhysics(trainRepo, trainId1);
      printPhysics(trainRepo, trainId2);

      // Scheduler
      TrafficScheduler scheduler = new TrafficScheduler( physicsEngine);

      System.out.println("\n=== SCHEDULE TRAIN " + trainId1 + " dep=" + dep1 + " ===");
      TrainSchedule s1 = scheduler.scheduleTrain(trainId1, path, dep1);
      s1.printSchedule();

      System.out.println("\n=== SCHEDULE TRAIN " + trainId2 + " dep=" + dep2 + " ===");
      TrainSchedule s2 = scheduler.scheduleTrain(trainId2, path, dep2);
      s2.printSchedule();

      System.out.println("\n>>> DONE");

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private static void printPhysics(TrainRepository trainRepo, int trainId) {
    TrainPhysicsData data = trainRepo.getTrainPhysicsData(trainId);
    if (data == null) {
      System.out.println("PHYSICS: trainId=" + trainId + " -> NULL (no data / no active composition?)");
      return;
    }
    System.out.printf(
        "PHYSICS train=%d: mass=%.1f tons power=%.0f kW max=%.0f km/h%n",
        trainId,
        data.getTotalMassTons(),
        data.getTotalPowerKw(),
        data.getMaxPhysicalSpeedKmh()
    );
  }
}
