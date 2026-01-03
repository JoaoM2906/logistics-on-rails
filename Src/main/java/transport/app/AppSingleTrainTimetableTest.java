package transport.app;

import transport.calc.PhysicsEngine;
import transport.calc.model.PhysicalSegment;
import transport.calc.RoutePlannerService;
import transport.calc.DefaultRoutePlannerService;

import transport.domain.SchedulerReadRepository;
import transport.domain.OracleSchedulerReadRepository;
import transport.domain.TrainPhysicsData;
import transport.domain.TrainRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDateTime;
import java.util.List;

public class AppSingleTrainTimetableTest {

  public static void main(String[] args) {
    System.out.println(">>> AppSingleTrainTimetableTest");

    String url = "jdbc:oracle:thin:@db.freesql.com:1521/19c_fy05s";
    String user = "SQL_1241343_SCHEMA_O7UWA";
    String pass = "NBABIA61R3!Y1Dv559A9EGUJHT6BPG";

    long routeId = 1;   
    int trainId = 5421; 

    try (Connection conn = DriverManager.getConnection(url, user, pass)) {

      // 1) DB read repos
      SchedulerReadRepository readRepo = new OracleSchedulerReadRepository(conn);
      TrainRepository trainRepo = new TrainRepository(conn);

      // 2) Services
      PhysicsEngine physics = new PhysicsEngine(trainRepo);
      RoutePlannerService planner = new DefaultRoutePlannerService(readRepo);



      // 3) Build physical path from DB (PL/SQL)
      List<PhysicalSegment> path = planner.buildPhysicalPath(routeId);
      System.out.println("Path size = " + path.size());

      // 4) Compute timetable for one train (placeholder: just print segment ETAs)
      LocalDateTime depart = LocalDateTime.of(2025, 11, 21, 8, 0);
      LocalDateTime t = depart;

      System.out.println("Departure = " + t);

      for (PhysicalSegment s : path) {
        double minutes = physics.calculateTravelTime(trainId, s);
        long seconds = Math.round(minutes * 60.0);
        LocalDateTime t2 = t.plusSeconds(seconds);

        System.out.printf("seg=%d len=%.0f max=%.0f siding=%.0f  %s -> %s%n",
            s.getSegmentId(),
            s.getLengthMeters(),
            s.getMaxSpeedKmh(),
            s.getSidingLengthMeters(),
            t, t2
        );

        t = t2;
      }

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
