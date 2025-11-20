package warehouse;

import warehouse.Domain.Station;
import warehouse.Domain.StationIndex;
import warehouse.Infrastructure.ValidationError;
import warehouse.Mappers.StationCsvMapper;
import warehouse.Application.StationDatabase;
import warehouse.Tree.KDTree2D;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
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
    //  USEI06 – BUILD STATION INDEX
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

    // ============================================================
    //  USEI08 – RANGE SEARCH QUERIES
    // ============================================================

    System.out.println("\n=== USEI08 – Search by Geographical Area ===");
    runUsei08Demo(kdTree);
  }

  private static void runUsei08Demo(KDTree2D kdTree) {

    double latMinIberia = 36.0;
    double latMaxIberia = 44.5;
    double lonMinIberia = -10.0;
    double lonMaxIberia = 4.0;

    // Query 1
    System.out.println("\n[USEI08 - Query #1] PT city stations in Iberia:");
    List<Station> q1 = kdTree.searchByArea(
            latMinIberia, latMaxIberia,
            lonMinIberia, lonMaxIberia,
            Boolean.TRUE,
            null,
            "PT"
    );
    printQueryResult(q1);

    // Query 2
    System.out.println("\n[USEI08 - Query #2] ES main stations in Iberia:");
    List<Station> q2 = kdTree.searchByArea(
            latMinIberia, latMaxIberia,
            lonMinIberia, lonMaxIberia,
            null,
            Boolean.TRUE,
            "ES"
    );
    printQueryResult(q2);

    // Query 3
    System.out.println("\n[USEI08 - Query #3] PT+ES main city stations in Iberia:");
    List<Station> q3 = kdTree.searchByArea(
            latMinIberia, latMaxIberia,
            lonMinIberia, lonMaxIberia,
            Boolean.TRUE,
            Boolean.TRUE,
            "ALL"
    );
    printQueryResult(q3);
  }

  private static void printQueryResult(List<Station> stations) {
    System.out.println("Total stations found: " + stations.size());

    int limit = Math.min(15, stations.size());
    for (int i = 0; i < limit; i++) {
      System.out.println(" - " + stations.get(i));
    }
  }

  /**
   * Lê o CSV linha a linha, trata aspas e vírgulas corretamente
   * e usa StationCsvMapper para criar as Station.
   */

  private static List<Station> readStationsWithQuotedCsv(String csvPath,
      List<ValidationError> errors) throws IOException {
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

        String[] columns = parseCsvLineWithQuotes(line, ',');

        Station station = mapper.map(columns, lineNumber, errors, fileName);
        if (station != null) {
          stations.add(station);
        }
      }

    } finally {
      if (reader != null) {
        reader.close();
      }
    }

    return stations;
  }

  /**
   * Faz o parse de uma linha CSV respeitando aspas.
   * Exemplo:
   * FR,"('Europe/Paris',)",CET,Chateau-Arnoux-St-Auban,44.08179,6.001625,True,False,False
   */
  private static String[] parseCsvLineWithQuotes(String line, char separator) {
    // Caso simples: sem aspas -> split normal
    if (line.indexOf('"') == -1) {
      return line.split(String.valueOf(separator), -1);
    }

    List<String> columns = new ArrayList<>();
    StringBuilder current = new StringBuilder();
    boolean inQuotes = false;

    int length = line.length();
    for (int i = 0; i < length; i++) {
      char c = line.charAt(i);

      if (c == '"') {
        inQuotes = !inQuotes;
        // não adicionamos a aspa ao conteúdo
      } else if (c == separator && !inQuotes) {
        columns.add(current.toString());
        current.setLength(0);
      } else {
        current.append(c);
      }
    }

    // última coluna
    columns.add(current.toString());

    String[] result = new String[columns.size()];
    for (int i = 0; i < columns.size(); i++) {
      result[i] = columns.get(i);
    }
    return result;
  }

  /**
   * Mostra um resumo agregado dos tipos de erro de validação.
   * Não usa streams nem lambdas.
   */
  private static void printErrorSummary(List<ValidationError> errors) {

    int missingLat = 0;
    int missingLon = 0;
    int invalidLatFormat = 0;
    int invalidLonFormat = 0;
    int latOutOfRange = 0;
    int lonOutOfRange = 0;

    for (int i = 0; i < errors.size(); i++) {
      String text = errors.get(i).toString();

      if (text.contains("Latitude is missing")) {
        missingLat++;
      } else if (text.contains("Longitude is missing")) {
        missingLon++;
      } else if (text.contains("Invalid latitude format")) {
        invalidLatFormat++;
      } else if (text.contains("Invalid longitude format")) {
        invalidLonFormat++;
      } else if (text.contains("Latitude out of valid range")) {
        latOutOfRange++;
      } else if (text.contains("Longitude out of valid range")) {
        lonOutOfRange++;
      }
    }

    System.out.println("\n=== Validation Summary ===");
    System.out.println("Total errors                : " + errors.size());
    System.out.println(" - Missing latitude         : " + missingLat);
    System.out.println(" - Missing longitude        : " + missingLon);
    System.out.println(" - Invalid latitude format  : " + invalidLatFormat);
    System.out.println(" - Invalid longitude format : " + invalidLonFormat);
    System.out.println(" - Latitude out of range    : " + latOutOfRange);
    System.out.println(" - Longitude out of range   : " + lonOutOfRange);
    System.out.println("==========================");
  }
}
