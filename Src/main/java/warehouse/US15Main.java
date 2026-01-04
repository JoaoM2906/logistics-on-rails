package warehouse;

import transport.app.NetworkOptimizationService;

import java.util.Scanner;

/**
 * US15 - Risk-Aware Shortest Paths (Bellman-Ford)
 *
 * Console runner for ESINF Sprint 3.
 * Loads the dataset and computes the shortest path
 * between two stations using Bellman-Ford.
 */
public class US15Main {

    // Paths exactly like the rest of the project
    private static final String STATIONS_CSV =
            "src/main/java/warehouse/data/stationData/stations.csv";

    private static final String STATION_TO_STATION_CSV =
            "src/main/java/warehouse/data/stationData/station_to_station.csv";

    public static void main(String[] args) {

        System.out.println("==============================================");
        System.out.println(" ESINF Sprint 3 - US15 (Risk-Aware Shortest Path)");
        System.out.println("==============================================\n");

        NetworkOptimizationService service =
                new NetworkOptimizationService(STATIONS_CSV, STATION_TO_STATION_CSV);

        Scanner sc = new Scanner(System.in);

        try {
            System.out.print("Enter source station ID (stid): ");
            int fromId = Integer.parseInt(sc.nextLine().trim());

            System.out.print("Enter target station ID (stid): ");
            int toId = Integer.parseInt(sc.nextLine().trim());

            System.out.println("\n--- US15 Result ---\n");
            System.out.println(service.runUS15(fromId, toId));

        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter numeric station IDs.");
        } finally {
            sc.close();
        }
    }
}
