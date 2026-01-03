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
    System.out.println(">>> AppDispatchListTest (Full Integration)");

    // Configuração da BD (Ajusta se necessário)
    String url = "jdbc:oracle:thin:@db.freesql.com:1521/19c_fy05s";
    String user = "SQL_1241343_SCHEMA_O7UWA";
    String pass = "NBABIA61R3!Y1Dv559A9EGUJHT6BPG";

    try (Connection conn = DriverManager.getConnection(url, user, pass)) {

      // 1. Repositories
      SchedulerReadRepository readRepo = new OracleSchedulerReadRepository(conn);
      TrainRepository trainRepo = new TrainRepository(conn);

      // 2. Services
      RoutePlannerService planner = new DefaultRoutePlannerService(readRepo);
      PhysicsEngine physicsEngine = new PhysicsEngine(trainRepo);

      // 3. Scheduler (Agora com Física!)
      TrafficScheduler scheduler = new TrafficScheduler(physicsEngine);

      // 4. Orchestrator
      DispatchOrchestrator orchestrator =
          new DispatchOrchestrator(planner, scheduler, trainRepo, true);

      // 5. Input Data (Cenário de Teste)
      // Comboio 1: Passageiro (Prioridade Alta, parte 08:00)
      // Comboio 2: Mercadoria (Prioridade Baixa, parte 08:05, mesma rota ou conflituosa)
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

      // 6. Executar Dispatch
      System.out.println("--- STARTING DISPATCH ---");
      List<TrainSchedule> schedules = orchestrator.dispatchTrains(inputs);

      // 7. Imprimir Resultados
      System.out.println("\n>>> DISPATCH COMPLETE. GENERATED SCHEDULES:");
      for (TrainSchedule ts : schedules) {
        ts.printSchedule(); // Usa o novo método printSchedule() com eventos ricos
        System.out.println();
      }

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}