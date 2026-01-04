/*package transport.app;

import transport.calc.PhysicsEngine;
import transport.calc.SmartDispatcher;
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
            // Initialize Repositories and Engines
            TrainRepository trainRepo = new TrainRepository(conn);
            TopologyRepository topoRepo = new TopologyRepository(conn);
            PhysicsEngine physics = new PhysicsEngine(trainRepo);

            TrafficScheduler scheduler = new TrafficScheduler(topoRepo, physics);

            // --- CREATE TEST ROUTE ---
            List<LineSegment> route = new ArrayList<>();
            // Segment 1: Has Siding (Allows crossing)
            LineSegment s1 = new LineSegment(); s1.setId(1); s1.setLength(2618); s1.setMaxSpeed(100); s1.setSidingLength(1000);
            // Segment 3: No Siding (Single track, causes conflict)
            LineSegment s3 = new LineSegment(); s3.setId(3); s3.setLength(2443); s3.setMaxSpeed(100); s3.setSidingLength(0);
            route.add(s1); route.add(s3);

            System.out.println(">>> CALCULATING PRIORITIES (Weighted Scoring)...");

            // Unsorted Request List
            List<SmartDispatcher.DispatchRequest> pendingList = new ArrayList<>();

            // SCENARIO: 2 Trains want to depart at 08:00
            LocalDateTime rushHour = LocalDateTime.of(2025, 10, 3, 8, 0);

            // Train A: Freight (Slow, Low Priority)
            pendingList.add(new SmartDispatcher.DispatchRequest(
                    5421, route, rushHour,
                    1,   // Priority 1
                    80.0 // Slower simulation
            ));

            // Train B: High Speed Passenger (Fast, High Priority)
            pendingList.add(new SmartDispatcher.DispatchRequest(
                    5421, route, rushHour,
                    2,    // Priority 2
                    220.0 // Fast simulation
            ));

            // 1. SMART SORTING
            SmartDispatcher.sortTrains(pendingList);

            // 2. EXECUTE IN CORRECT ORDER
            for (SmartDispatcher.DispatchRequest req : pendingList) {
                System.out.printf("\n--- Processing Train %d (Score: %.2f) ---\n", req.trainId, req.finalScore);
                System.out.println("Criteria: Priority=" + req.servicePriority + ", MaxSpeed=" + req.maxSpeed);

                scheduler.scheduleTrain(req.trainId, req.route, req.departureTime);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}

            */