package transport.app;

import transport.calc.PhysicsEngine;
import transport.calc.TrafficScheduler;
import transport.domain.LineSegment;
import transport.domain.TrainSchedule;
import transport.domain.TopologyRepository;
import transport.domain.TrainRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AppSchedulerTest {

    public static void main(String[] args) {
        System.out.println(">>> Starting Scheduling and Conflict Test...");

        // 1. CONFIGURATION
        String url = "jdbc:oracle:thin:@db.freesql.com:1521/19c_fy05s";
        String user = "SQL_1241343_SCHEMA_O7UWA";
        String pass = "NBABIA61R3!Y1Dv559A9EGUJHT6BPG";

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {

            // 2. Initialize Repositories and Engines
            TrainRepository trainRepo = new TrainRepository(conn);
            TopologyRepository topoRepo = new TopologyRepository(conn);
            PhysicsEngine physics = new PhysicsEngine(trainRepo);

            // Using the new "Perfect" TrafficScheduler
            TrafficScheduler scheduler = new TrafficScheduler(topoRepo, physics);

            // 3. DEFINE THE ROUTE MANUALLY (Simulating Dijkstra output)
            // We create the list of segments that the train must pass through.
            List<LineSegment> testRoute = new ArrayList<>();

            // Segment 1 (e.g., S. Bento -> Campanhã)
            LineSegment s1 = new LineSegment();
            s1.setId(1);         // Important for conflict detection
            s1.setLength(2618);  // Meters
            s1.setMaxSpeed(100); // km/h
            s1.setHasSiding(true);
            testRoute.add(s1);

            // Segment 3 (e.g., Campanhã -> Contumil)
            LineSegment s2 = new LineSegment();
            s2.setId(3);
            s2.setLength(2443);
            s2.setMaxSpeed(100);
            testRoute.add(s2);

            // 4. SCENARIO SETUP
            int trainId = 5421; // Our heavy train

            // Train 1 departs at 08:00
            LocalDateTime departure1 = LocalDateTime.of(2025, 10, 3, 8, 0);

            // Train 2 departs at 08:01 (Should cause conflict on Segment 1)
            LocalDateTime departure2 = LocalDateTime.of(2025, 10, 3, 8, 1);

            // 5. EXECUTION

            System.out.println("\n--- Dispatching Train 1 (The Leader) ---");
            // We pass the 'testRoute' list instead of node IDs
            TrainSchedule schedule1 = scheduler.scheduleTrain(trainId, testRoute, departure1);
            schedule1.printSchedule();

            System.out.println("\n--- Dispatching Train 2 (The Follower - Expect Conflict) ---");
            // Same route, same train ID (for physics test), but different time
            TrainSchedule schedule2 = scheduler.scheduleTrain(trainId, testRoute, departure2);
            schedule2.printSchedule();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}