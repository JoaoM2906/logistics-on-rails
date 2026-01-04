/*package transport.app;

import transport.calc.PhysicsEngine;
import transport.domain.LineSegment;
import transport.domain.TopologyRepository;
import transport.domain.TrainRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import java.util.Map;

public class AppRealDataTest {
    public static void main(String[] args) {
        System.out.println(">>> REUSING APP_REAL_DATA_TEST (UPDATED) <<<");

        // 1. CONNECTION DATA
        String url = "jdbc:oracle:thin:@db.freesql.com:1521/19c_fy05s";
        String user = "SQL_1241343_SCHEMA_O7UWA";
        String pass = "NBABIA61R3!Y1Dv559A9EGUJHT6BPG";

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {

            // 2. INITIALIZE REPOSITORIES
            TopologyRepository topoRepo = new TopologyRepository(conn);
            TrainRepository trainRepo = new TrainRepository(conn);
            PhysicsEngine physics = new PhysicsEngine(trainRepo);

            // --------------------------------------------------------
            // TEST A: TRAIN DATA (Vehicle)
            // --------------------------------------------------------
            int trainId = 5421;
            System.out.println("\n--- A. Reading Data for Train " + trainId + " ---");

            // New method created in TrainRepository
            double trainLength = trainRepo.getTrainLengthMeters(trainId);
            System.out.println("   -> Total Length (DB): " + trainLength + " meters");

            if (trainLength <= 0) System.err.println("   ❌ WARNING: Invalid length (0 or SQL error).");

            // --------------------------------------------------------
            // TEST B: TRACK DATA (Topology)
            // --------------------------------------------------------
            System.out.println("\n--- B. Reading Network Data (Segment 21) ---");
            Map<Integer, List<LineSegment>> network = topoRepo.loadNetworkSegments();

            // Search for Segment 21 in Line 7 (where we know it exists)
            // Or search everywhere if line is unknown
            LineSegment seg21 = null;
            for (List<LineSegment> line : network.values()) {
                for (LineSegment s : line) {
                    if (s.getId() == 21) {
                        seg21 = s;
                        break;
                    }
                }
            }

            if (seg21 != null) {
                System.out.println("   -> Segment 21 found.");
                System.out.println("   -> Siding Length (DB): " + seg21.getSidingLength() + " meters");

                // --------------------------------------------------------
                // TEST C: CROSSING VALIDATION (Final Logic)
                // --------------------------------------------------------
                System.out.println("\n--- C. Does the Train fit in the Siding? ---");

                boolean hasSiding = seg21.hasSiding(); // Checks if > 0
                boolean fits = seg21.getSidingLength() >= trainLength;

                System.out.println("   1. Has Siding? " + (hasSiding ? "YES" : "NO"));
                System.out.println("   2. Train fits? " + (fits ? "YES" : "NO"));

                if (hasSiding && fits) {
                    System.out.println("\n✅ DECISION: Scheduler allows CROSSING (Double Line Logic).");
                } else {
                    System.out.println("\n⚠️ DECISION: Scheduler forces SINGLE LINE (Crossing Blocked).");
                }

            } else {
                System.err.println("❌ Error: Segment 21 not found in the loaded network.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

 */