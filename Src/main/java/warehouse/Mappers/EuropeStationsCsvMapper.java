// src/warehouse/Mappers/StationCsvMapper.java
package warehouse.Mappers;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import warehouse.Domain.EuropeanStation;
import warehouse.Infrastructure.CsvMapper;
import warehouse.Infrastructure.ValidationError;

import java.util.List;

/**
 * Maps rows from stations.csv into immutable {@link EuropeanStation} objects.
 * <p>
 * Expected format (9 columns, semicolon-separated):
 * country;time_zone;time_zone_group;station;latitude;longitude;is_city;is_main_station;is_airport
 * <p>
 * Example:
 * FR;('Europe/Paris');CET;Chateau-Arnoux-St-Auban;44.08179;6.001625;True;False;False
 *
 */
public class EuropeStationsCsvMapper implements CsvMapper<EuropeanStation> {

  @Override
  public EuropeanStation map(String[] columns, int lineNumber, List<ValidationError> errors, String fileName) {

    // 1. Verify exact column count
    if (columns.length != 9) {
      errors.add(new ValidationError(fileName, lineNumber,
          "Expected exactly 9 columns, found " + columns.length));
      return null;
    }

    try {
      String country       = columns[0].trim();
      String timeZone      = columns[1].trim();       // e.g. ('Europe/Paris',)
      String timeZoneGroup = columns[2].trim();       // e.g. CET
      String stationName   = columns[3].trim();
      String latStr        = columns[4].trim();
      String lonStr        = columns[5].trim();
      String isCityStr     = columns[6].trim();
      String isMainStr     = columns[7].trim();
      String isAirportStr  = columns[8].trim();

      // 2. Mandatory field validation
      if (country.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Country cannot be empty"));
        return null;
      }
      if (timeZoneGroup.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Time zone group cannot be empty"));
        return null;
      }
      if (stationName.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Station name cannot be empty"));
        return null;
      }

      // 3. Parse and validate latitude
      if (latStr == null || latStr.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Latitude is missing"));
        return null;
      }

      double latitude;
      try {
        latitude = Double.parseDouble(latStr);
      } catch (NumberFormatException e) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Invalid latitude format: " + latStr));
        return null;
      }

      if (latitude < -90.0 || latitude > 90.0) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Latitude out of valid range [-90, 90]: " + latStr));
        return null;
      }

      // 4. Parse and validate longitude
      if (lonStr == null || lonStr.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Longitude is missing"));
        return null;
      }

      double longitude;
      try {
        longitude = Double.parseDouble(lonStr);
      } catch (NumberFormatException e) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Invalid longitude format: " + lonStr));
        return null;
      }

      if (longitude < -180.0 || longitude > 180.0) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Longitude out of valid range [-180, 180]: " + lonStr));
        return null;
      }

      // 5. Parse boolean flags (True/False strings) with strict validation
      Boolean isCity = parseBooleanStrict(isCityStr, "is_city", fileName, lineNumber, errors);
      Boolean isMainStation = parseBooleanStrict(isMainStr, "is_main_station", fileName, lineNumber, errors);
      Boolean isAirport = parseBooleanStrict(isAirportStr, "is_airport", fileName, lineNumber, errors);

      if (isCity == null || isMainStation == null || isAirport == null) {
        return null;
      }


      // 6. All validations passed → create immutable Station
      return new EuropeanStation(
          country,
          timeZone.isEmpty() ? "('Unknown',)" : timeZone,   // safe fallback
          timeZoneGroup,
          stationName,
          latitude,
          longitude,
          isCity,
          isMainStation,
          isAirport
      );

    } catch (Exception e) {
      // Catch-all for any unexpected error (should never happen with the checks above)
      errors.add(new ValidationError(fileName, lineNumber,
          "Unexpected error processing station: " + e.getMessage()));
      return null;
    }
  }
  private Boolean parseBooleanStrict(String raw,
      String fieldName,
      String fileName,
      int lineNumber,
      List<ValidationError> errors) {

    String value = raw.trim();

    if ("True".equalsIgnoreCase(value)) {
      return Boolean.TRUE;
    }
    if ("False".equalsIgnoreCase(value)) {
      return Boolean.FALSE;
    }

    errors.add(new ValidationError(
        fileName,
        lineNumber,
        "Invalid boolean value for " + fieldName + " (expected True/False): " + raw
    ));
    return null;
  }
  public static List<EuropeanStation> readStationsWithQuotedCsv(
      String csvPath, List<ValidationError> errors) throws IOException {

    List<EuropeanStation> europeanStations = new ArrayList<>();
    File file = new File(csvPath);
    String fileName = file.getName();

    EuropeStationsCsvMapper mapper = new EuropeStationsCsvMapper();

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

        EuropeanStation st = mapper.map(cols, lineNumber, errors, fileName);
        if (st != null) europeanStations.add(st);
      }

    } finally {
      if (reader != null) reader.close();
    }

    return europeanStations;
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
}