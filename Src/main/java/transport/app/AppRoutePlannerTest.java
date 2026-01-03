/*package transport.app;

import transport.calc.DefaultRoutePlannerService;
import transport.calc.RoutePlannerService;
import transport.domain.LineSegment;
import transport.domain.OracleSchedulerReadRepository;
import transport.domain.SchedulerReadRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

public class AppRoutePlannerTest {

  public static void main(String[] args) {
    System.out.println(">>> RoutePlanner TEST (PKG_SCHEDULER_READ)");

    String url = "jdbc:oracle:thin:@db.freesql.com:1521/19c_fy05s";
    String user = "SQL_1241343_SCHEMA_O7UWA";
    String pass = "NBABIA61R3!Y1Dv559A9EGUJHT6BPG";

    long routeId = 1;

    try (Connection conn = DriverManager.getConnection(url, user, pass)) {

      SchedulerReadRepository repo = new OracleSchedulerReadRepository(conn);
      RoutePlannerService planner = new DefaultRoutePlannerService(repo);

      List<LineSegment> path = planner.buildPhysicalPath(routeId);

      System.out.println("Route " + routeId + " path size = " + path.size());
      for (int i = 0; i < Math.min(path.size(), 20); i++) {
        LineSegment s = path.get(i);
        System.out.printf("  #%02d segId=%d len=%.0f maxSpeed=%.0f siding=%.0f%n",
            (i + 1), s.getId(), s.getLength(), s.getMaxSpeed(), s.getSidingLength());
      }

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}


 */