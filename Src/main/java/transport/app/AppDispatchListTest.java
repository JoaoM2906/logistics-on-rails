package transport.app;

import transport.calc.DefaultRoutePlannerService;
import transport.calc.DispatchOrchestrator;
import transport.calc.PhysicsEngine;
import transport.calc.RoutePlannerService;
import transport.calc.SmartDispatcher.ServicePriority;
import transport.calc.TrafficScheduler;
import transport.domain.OracleSchedulerReadRepository;
import transport.domain.SchedulerReadRepository;
import transport.domain.TrainRepository;
import transport.domain.TrainSchedule;

import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDateTime;
import java.util.List;

public class AppDispatchListTest {

  public static void main(String[] args) {
    System.out.println(">>> AppDispatchListTest");

    String url = "jdbc:oracle:thin:@db.freesql.com:1521/19c_fy05s";
    String user = "SQL_1241343_SCHEMA_O7UWA";
    String pass = "NBABIA61R3!Y1Dv559A9EGUJHT6BPG";

    try (Connection conn = DriverManager.getConnection(url, user, pass)) {

      SchedulerReadRepository readRepo = new OracleSchedulerReadRepository(conn);
      RoutePlannerService planner = new DefaultRoutePlannerService(readRepo);

      TrainRepository trainRepo = new TrainRepository(conn);
      PhysicsEngine physicsEngine = new PhysicsEngine(trainRepo);

      TrafficScheduler scheduler = new TrafficScheduler(physicsEngine);

      DispatchOrchestrator orchestrator =
          new DispatchOrchestrator(planner, scheduler, trainRepo, true);

      List<DispatchOrchestrator.TrainDispatchInput> inputs = List.of(
          new DispatchOrchestrator.TrainDispatchInput(
              5421, 1, LocalDateTime.of(2025, 11, 21, 8, 0),
              ServicePriority.PASSENGER, null
          ),
          new DispatchOrchestrator.TrainDispatchInput(
              5435, 2, LocalDateTime.of(2025, 11, 21, 8, 5),
              ServicePriority.FREIGHT, null
          ),
          new DispatchOrchestrator.TrainDispatchInput(
              5437, 2, LocalDateTime.of(2025, 11, 21, 8, 10),
              ServicePriority.EMERGENCY, null
          )
      );

      List<TrainSchedule> schedules = orchestrator.dispatchTrains(inputs);

      System.out.println(">>> Done. Built schedules = " + schedules.size());

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
