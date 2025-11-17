//package transport;
//
//import transport.calc.TravelPlanResult;
//import transport.calc.TravelTimeCalculator;
//import transport.data.SampleRailData;
//import transport.model.*;
//import warehouse.Domain.Station;
//
//import java.util.*;
//import java.util.function.Function;
//
///**
// * CLI demo for USLP03 – Estimate travel time between two directly connected stations.
// * - Allows multiple trip calculations in one session.
// * - Only valid unique destinations and feasible locomotives are shown.
// */
//public class TransportTest {
//
//    private static final Scanner in = new Scanner(System.in);
//
//    public static void main(String[] args) {
//        System.out.println("=== USLP03: Travel Time Estimator ===\n");
//
//        List<Station> allStations = new ArrayList<>(SampleRailData.stationIndex().values());
//        allStations.sort(Comparator.comparing(Station::name));
//
//        List<DirectConnection> allConnections = SampleRailData.connections();
//
//        while (true) {
//            System.out.println("\n--- Menu ---");
//            System.out.println("1) Calculate new trip");
//            System.out.println("2) Exit");
//            System.out.print("Select option: ");
//            String choice = in.nextLine().trim();
//
//            if ("2".equalsIgnoreCase(choice)) {
//                System.out.println("Exiting program. Goodbye!");
//                break;
//            } else if (!"1".equalsIgnoreCase(choice)) {
//                System.out.println("Invalid option.");
//                continue;
//            }
//
//            // ===== Select origin =====
//            System.out.println("\nAvailable origin stations:");
//            printIndexed(allStations, Station::name);
//            Station from = askChoice("Select origin station: ", allStations);
//
//            // ===== Determine possible destinations =====
//            Map<String, Station> uniqueDests = new LinkedHashMap<>();
//            for (DirectConnection c : allConnections) {
//                if (c.from().equals(from)) uniqueDests.putIfAbsent(c.to().code(), c.to());
//                else if (c.to().equals(from)) uniqueDests.putIfAbsent(c.from().code(), c.from());
//            }
//
//            List<Station> possibleDests = new ArrayList<>(uniqueDests.values());
//            if (possibleDests.isEmpty()) {
//                System.out.println("No direct destinations available from " + from.name());
//                continue;
//            }
//
//            // ===== Select destination =====
//            System.out.println("\nPossible destinations from " + from.name() + ":");
//            printIndexed(possibleDests, Station::name);
//            Station to = askChoice("Select destination station: ", possibleDests);
//
//            // ===== Determine valid locomotives =====
//            List<Locomotive> allLocos = SampleRailData.locomotives();
//            List<Locomotive> validLocos = new ArrayList<>();
//
//            for (DirectConnection c : allConnections) {
//                if (c.matches(from, to)) {
//                    double maxLimit = c.segments().stream()
//                            .mapToDouble(TrackSegment::speedLimitKph)
//                            .max().orElse(0.0);
//                    for (Locomotive loco : allLocos) {
//                        if (loco.maxSpeedKph() >= 0.7 * maxLimit && !validLocos.contains(loco)) {
//                            validLocos.add(loco);
//                        }
//                    }
//                }
//            }
//
//            if (validLocos.isEmpty()) {
//                System.out.println("\nNo compatible locomotives found for this connection.");
//                continue;
//            }
//
//            // ===== Select locomotive =====
//            System.out.println("\nAvailable locomotives for this connection:");
//            printIndexed(validLocos, Locomotive::toString);
//            Locomotive loco = askChoice("Select locomotive: ", validLocos);
//
//            // ===== Compute and display results =====
//            TravelTimeCalculator calc = new TravelTimeCalculator();
//            try {
//                TravelPlanResult res = calc.estimateDirect(from, to, loco, allConnections);
//
//                System.out.printf("%nTrip: %s → %s%n", res.from().name(), res.to().name());
//                System.out.printf("Locomotive: %s%n%n", loco.model());
//
//                System.out.println("Sections (in order):");
//                res.sections().forEach(s -> System.out.println("  - " + s));
//
//                System.out.printf("%nTotal distance: %.2f km%n", res.totalKm());
//                System.out.printf("Estimated time: %.2f minutes (%.2f hours)%n",
//                        res.totalMinutes(), res.totalMinutes() / 60.0);
//
//            } catch (IllegalArgumentException e) {
//                System.out.println("\nError: " + e.getMessage());
//            }
//
//            System.out.println("\nWould you like to plan another trip? (y/n): ");
//            String again = in.nextLine().trim().toLowerCase();
//            if (!again.startsWith("y")) {
//                System.out.println("Goodbye!");
//                break;
//            }
//        }
//    }
//
//    // ===== Helpers =====
//
//    private static <T> void printIndexed(List<T> list, Function<T, String> labelFn) {
//        for (int i = 0; i < list.size(); i++) {
//            System.out.printf("  %2d) %s%n", i + 1, labelFn.apply(list.get(i)));
//        }
//    }
//
//    private static <T> T askChoice(String prompt, List<T> list) {
//        while (true) {
//            System.out.print(prompt);
//            try {
//                int idx = Integer.parseInt(in.nextLine().trim());
//                if (idx >= 1 && idx <= list.size()) return list.get(idx - 1);
//            } catch (NumberFormatException ignored) {}
//            System.out.println("Invalid choice. Try again.");
//        }
//    }
//}
