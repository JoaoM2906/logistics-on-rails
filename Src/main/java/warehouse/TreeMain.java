package warehouse;

import warehouse.Application.StationDatabase;
import warehouse.Domain.Station;
import warehouse.Domain.StationIndex;
import warehouse.Domain.DistanceKey;
import warehouse.Infrastructure.ValidationError;
import warehouse.Mappers.StationCsvMapper;
import warehouse.Tree.KDTree2D;
import warehouse.Tree.KDTreeRangeSearch;
import warehouse.Tree.NearestN;
import warehouse.Tree.RadiusSearch;
import warehouse.Tree.RadiusSearch.CountryStats;
import warehouse.Tree.RadiusSearch.Result;
import warehouse.util.GeoUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class TreeMain {

    public static void main(String[] args) {

        System.out.println("Type the path to the stations CSV file:");
        Scanner scanner = new Scanner(System.in);
        String csvPath = scanner.nextLine();
        File file = new File(csvPath);

        if (!file.exists()) {
            System.err.println("ERROR: File does not exist: " + csvPath);
            return;
        }

        System.out.println("Using CSV file: " + csvPath);
        System.out.println("=== USEI06 – Loading CSV ===");

        List<ValidationError> errors = new ArrayList<>();
        List<Station> stations;

        try {
            stations = readStationsWithQuotedCsv(csvPath, errors);
        } catch (IOException e) {
            System.err.println("Erro ao ler CSV: " + e.getMessage());
            return;
        }

        System.out.println("Loaded " + stations.size() + " valid stations");
        System.out.println("Found " + errors.size() + " validation errors");

        if (!errors.isEmpty()) {
            System.out.println("\nFirst 20 errors:");
            int max = Math.min(20, errors.size());
            for (int i = 0; i < max; i++) {
                System.out.println(errors.get(i));
            }
        }

        printErrorSummary(errors);

        // ============================================================
        //  USEI06 – BUILD STATION INDEX (AVL Trees)
        // ============================================================

        System.out.println("\n=== USEI06 – Building Station Index (AVL Trees) ===");

        StationIndex index = new StationIndex();
        for (Station s : stations) {
            index.addStation(s);
        }

        System.out.println("Stations sorted by latitude : " + index.getStationsSortedByLatitude().size());
        System.out.println("Stations sorted by longitude: " + index.getStationsSortedByLongitude().size());

        // Small sample for USEI06
        System.out.println("\nStations in latitude range [40, 41]:");
        List<Station> latRange = index.getStationsByLatitudeRange(40.0, 41.0);
        for (int i = 0; i < Math.min(10, latRange.size()); i++) {
            System.out.println(latRange.get(i));
        }

        // ============================================================
        //  USEI07 – BUILD KD-TREE
        // ============================================================

        StationDatabase db = new StationDatabase(stations, index);
        System.out.println("\n=== USEI07 – Building Balanced 2D KD-Tree ===");

        KDIndex kdIndex = new KDIndex();
        KDTree2D kdTree = kdIndex.buildFrom(db);

        // Serviço da USEI08
        KDTreeRangeSearch rangeSearch = new KDTreeRangeSearch(kdTree);

        // ============================================================
        //  MENU INTERATIVO (USEI08 / USEI09 / USEI10)
        // ============================================================

        boolean running = true;
        while (running) {
            System.out.println("\n==== MENU ====");
            System.out.println("1 - USEI08 (range search demo)");
            System.out.println("2 - USEI09 (nearest-N search)");
            System.out.println("3 - USEI10 (radius search + density summary)");
            System.out.println("4 - Exit");
            System.out.print("Choose an option: ");

            String opt = scanner.nextLine().trim();
            switch (opt) {
                case "1" -> runUsei08Demo(rangeSearch);
                case "2" -> runUsei09Interactive(kdTree);
                case "3" -> runUsei10Interactive(kdTree);
                case "4" -> {
                    running = false;
                    System.out.println("Exiting...");
                }
                default -> System.out.println("Unknown option, try again.");
            }
        }

        scanner.close();
    }

    // ============================================================
    //                     USEI08 Demo
    // ============================================================

    private static void runUsei08Demo(KDTreeRangeSearch rangeSearch) {

        double latMinIberia = 36.0;
        double latMaxIberia = 44.5;
        double lonMinIberia = -10.0;
        double lonMaxIberia = 4.0;

        System.out.println("\n[USEI08 - Query #1] PT city stations in Iberia:");
        List<Station> q1 = rangeSearch.searchByArea(
                latMinIberia, latMaxIberia,
                lonMinIberia, lonMaxIberia,
                Boolean.TRUE,     // isCity
                null,             // isMainStation
                "PT"
        );
        printQueryResult(q1);

        System.out.println("\n[USEI08 - Query #2] ES main stations in Iberia:");
        List<Station> q2 = rangeSearch.searchByArea(
                latMinIberia, latMaxIberia,
                lonMinIberia, lonMaxIberia,
                null,             // isCity
                Boolean.TRUE,     // isMain
                "ES"
        );
        printQueryResult(q2);

        System.out.println("\n[USEI08 - Query #3] PT+ES main city stations in Iberia:");
        List<Station> q3 = rangeSearch.searchByArea(
                latMinIberia, latMaxIberia,
                lonMinIberia, lonMaxIberia,
                Boolean.TRUE,
                Boolean.TRUE,
                "ALL"             // no country filter
        );
        printQueryResult(q3);
    }


    private static void printQueryResult(List<Station> stations) {
        System.out.println("Total stations found: " + stations.size());
        for (Station s : stations) {
            System.out.println(" - " + s);
        }
    }

    // ============================================================
    //                     USEI09
    // ============================================================

    private static void runUsei09Interactive(KDTree2D kdTree) {
        Scanner scanner = new Scanner(System.in);

        try {
            System.out.println("\n=== USEI09 – Nearest-N Search ===");

            System.out.print("Enter target latitude: ");
            double lat = Double.parseDouble(scanner.nextLine().trim());

            System.out.print("Enter target longitude: ");
            double lon = Double.parseDouble(scanner.nextLine().trim());

            System.out.print("Enter N: ");
            int n = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Filter is_city? (true/false/empty): ");
            String rawCity = scanner.nextLine().trim();
            Boolean isCity =
                    (rawCity.isEmpty() || rawCity.equalsIgnoreCase("empty"))
                            ? null
                            : Boolean.parseBoolean(rawCity);

            System.out.print("Filter is_main_station? (true/false/empty): ");
            String rawMain = scanner.nextLine().trim();
            Boolean isMain =
                    (rawMain.isEmpty() || rawMain.equalsIgnoreCase("empty"))
                            ? null
                            : Boolean.parseBoolean(rawMain);

            System.out.print("Filter country? (PT/ES/ALL/empty): ");
            String rawCountry = scanner.nextLine().trim();
            String country =
                    (rawCountry.isEmpty() || rawCountry.equalsIgnoreCase("empty"))
                            ? null
                            : rawCountry.equalsIgnoreCase("ALL")
                            ? null
                            : rawCountry.toUpperCase();

            NearestN finder = new NearestN(kdTree);

            List<Station> nearest = finder.findNearestN(
                    lat, lon, n,
                    isCity, isMain, country, null
            );

            System.out.println("\nNearest " + n + " stations:");
            int limit = Math.min(n, nearest.size());

            for (int i = 0; i < limit; i++) {
                Station s = nearest.get(i);
                double d = GeoUtils.haversine(lat, lon, s.getLatitude(), s.getLongitude());

                System.out.printf("%2d) %-40s | %8.5f, %9.5f | %.2f km%n",
                        i + 1,
                        s.getName(),
                        s.getLatitude(),
                        s.getLongitude(),
                        d);
            }

            System.out.println("Total returned: " + nearest.size());

        } catch (Exception e) {
            System.out.println("Error during USEI09 search: " + e.getMessage());
        }
    }


    // ============================================================
    //                     USEI10
    // ============================================================

    private static void runUsei10Interactive(KDTree2D kdTree) {
        Scanner scanner = new Scanner(System.in);

        try {
            System.out.println("\n=== USEI10 – Radius Search & Density Summary ===");

            System.out.print("Enter target latitude: ");
            double lat = Double.parseDouble(scanner.nextLine().trim());

            System.out.print("Enter target longitude: ");
            double lon = Double.parseDouble(scanner.nextLine().trim());

            System.out.print("Enter radius in km: ");
            double radiusKm = Double.parseDouble(scanner.nextLine().trim());

            RadiusSearch radiusSearch = new RadiusSearch(kdTree);
            Result result = radiusSearch.searchWithinRadius(lat, lon, radiusKm);

            var tree = result.getStationsTree();
            var orderedStations = tree.inOrderTraversal(); // Stations sorted by distance ASC, name DESC

            System.out.println("\nStations within " + radiusKm
                    + " km (sorted by distance ASC, name DESC):");

            int index = 1;
            for (Station s : orderedStations) {
                double d = GeoUtils.haversine(
                        lat, lon,
                        s.getLatitude(), s.getLongitude()
                );

                System.out.printf("%2d) %-40s | %8.5f, %9.5f | %6.2f km | country=%s | isCity=%s%n",
                        index++,
                        s.getName(),
                        s.getLatitude(),
                        s.getLongitude(),
                        d,
                        s.getCountry(),
                        s.isCity());
            }

            System.out.println("\nTotal stations found: " + orderedStations.size());

            System.out.println("\nDensity summary by country (total / city / non-city):");
            for (Map.Entry<String, CountryStats> e
                    : result.getStatsByCountry().entrySet()) {

                String country = e.getKey();
                CountryStats stats = e.getValue();

                System.out.printf(" - %-3s : total=%d, city=%d, non-city=%d%n",
                        country,
                        stats.getTotal(),
                        stats.getCityCount(),
                        stats.getNonCityCount());
            }

        } catch (Exception e) {
            System.out.println("Error during USEI10 search: " + e.getMessage());
        }
    }

    // ============================================================
    //                     CSV LOADING (USEI06)
    // ============================================================

    private static List<Station> readStationsWithQuotedCsv(
            String csvPath, List<ValidationError> errors) throws IOException {

        List<Station> stations = new ArrayList<>();
        File file = new File(csvPath);
        String fileName = file.getName();

        StationCsvMapper mapper = new StationCsvMapper();

        BufferedReader reader = null;

        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            int lineNumber = 0;
            boolean skipHeader = true;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (skipHeader) {
                    skipHeader = false;
                    continue;
                }

                String[] cols = parseCsvLineWithQuotes(line, ',');

                Station st = mapper.map(cols, lineNumber, errors, fileName);
                if (st != null) stations.add(st);
            }

        } finally {
            if (reader != null) reader.close();
        }

        return stations;
    }

    private static String[] parseCsvLineWithQuotes(String line, char sep) {

        if (!line.contains("\""))
            return line.split(String.valueOf(sep), -1);

        List<String> cols = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == sep && !inQuotes) {
                cols.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }

        cols.add(cur.toString());

        return cols.toArray(new String[0]);
    }

    private static void printErrorSummary(List<ValidationError> errors) {

        int missingLat = 0, missingLon = 0;
        int invalidLatFmt = 0, invalidLonFmt = 0;
        int latRange = 0, lonRange = 0;

        for (ValidationError e : errors) {
            String msg = e.toString();

            if (msg.contains("Latitude is missing")) missingLat++;
            else if (msg.contains("Longitude is missing")) missingLon++;
            else if (msg.contains("Invalid latitude format")) invalidLatFmt++;
            else if (msg.contains("Invalid longitude format")) invalidLonFmt++;
            else if (msg.contains("Latitude out of valid range")) latRange++;
            else if (msg.contains("Longitude out of valid range")) lonRange++;
        }

        System.out.println("\n=== Validation Summary ===");
        System.out.println("Total errors                : " + errors.size());
        System.out.println(" - Missing latitude         : " + missingLat);
        System.out.println(" - Missing longitude        : " + missingLon);
        System.out.println(" - Invalid latitude format  : " + invalidLatFmt);
        System.out.println(" - Invalid longitude format : " + invalidLonFmt);
        System.out.println(" - Latitude out of range    : " + latRange);
        System.out.println(" - Longitude out of range   : " + lonRange);
        System.out.println("==========================");
    }
}
