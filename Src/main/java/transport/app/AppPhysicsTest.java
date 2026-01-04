/*package transport.app;

import transport.calc.PhysicsEngine;
import transport.domain.infrastructure.LineSegment;
import transport.domain.TrainPhysicsData;
import transport.domain.TrainRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class AppPhysicsTest {

    public static void main(String[] args) {
        System.out.println(">>> Starting Full Test...");

        // 1. CONFIGURATION (Place your real password here!)
        String url = "jdbc:oracle:thin:@db.freesql.com:1521/19c_fy05s";
        String user = "SQL_1241343_SCHEMA_O7UWA";
        String pass = "NBABIA61R3!Y1Dv559A9EGUJHT6BPG";

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            System.out.println("1. Oracle Connection: SUCCESS!");

            // 2. Prepare classes
            TrainRepository repo = new TrainRepository(conn);
            PhysicsEngine engine = new PhysicsEngine(repo);

            int trainId = 5421;

            // 3. DIAGNOSTICS: Let's see what is in the database
            System.out.println("\n--- Reading data for Train " + trainId + " ---");
            TrainPhysicsData data = repo.getTrainPhysicsData(trainId);

            if (data == null) {
                System.err.println("ERROR: Train not found or no composition!");
            } else {
                System.out.println("Total Mass: " + data.getTotalMassTons() + " tons");
                System.out.println("Power:      " + data.getTotalPowerKw() + " kW");
                System.out.println("Max Speed:  " + data.getMaxPhysicalSpeedKmh() + " km/h");

                // IMPORTANT WARNING
                if (data.getTotalPowerKw() <= 0) {
                    System.err.println("\n[!!!] ALERT: POWER IS ZERO!");
                    System.err.println("The train has no engine. Time will be infinite.");
                }
            }
            System.out.println("----------------------------------------------\n");

            // 4. PHYSICS CALCULATION (Only if there is power)
            if (data != null && data.getTotalPowerKw() > 0) {
                LineSegment testTrack = new LineSegment();
                testTrack.setLength(10000); // 10 km
                testTrack.setMaxSpeed(100); // 100 km/h

                double time = engine.calculateTravelTime(trainId, testTrack);
                System.out.printf(">>> FINAL RESULT: The train takes %.2f minutes. \n", time);
            }

        } catch (SQLException e) {
            System.err.println("SQL ERROR: " + e.getMessage());
        }
    }
}

 */