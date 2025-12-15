// src/warehouse/Mappers/StationCsvMapper.java
package warehouse.Mappers;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;

import warehouse.Domain.Station;
import warehouse.Infrastructure.CsvMapper;
import warehouse.Infrastructure.ValidationError;

/**
 * Maps rows from stations.csv into immutable {@link Station} objects.
 * <p>
 * Expected format (6 columns, comma-separated):
 * Station id,Station,Lat,Lon,CoordX,CoordY
 * <p>
 * Example:
 * 6,AALST,50.9453794204522,4.03099970664038,3185.96,131568.72
 */
public class StationCsvMapper implements CsvMapper<Station> {

  @Override
  public Station map(String[] columns, int lineNumber, List<ValidationError> errors, String fileName) {

    // 1. Verify exact column count
    if (columns.length != 6) {
      errors.add(new ValidationError(fileName, lineNumber,
          "Expected exactly 6 columns, found " + columns.length));
      return null;
    }

    try {
      String idStr     = columns[0].trim();
      String name      = columns[1].trim();
      String latStr    = columns[2].trim();
      String lonStr    = columns[3].trim();
      String coordXStr = columns[4].trim();
      String coordYStr = columns[5].trim();

      // 2. Mandatory field validation
      if (idStr.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Station id cannot be empty"));
        return null;
      }
      if (name.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Station name cannot be empty"));
        return null;
      }

      // 3. Parse and validate station id
      int id;
      try {
        id = Integer.parseInt(idStr);
      } catch (NumberFormatException e) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Invalid station id format: " + idStr));
        return null;
      }
      if (id <= 0) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Station id must be > 0: " + idStr));
        return null;
      }

      // 4. Parse and validate latitude
      double latitude;
      if (latStr.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Lat is missing"));
        return null;
      }
      try {
        latitude = Double.parseDouble(latStr);
      } catch (NumberFormatException e) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Invalid Lat format: " + latStr));
        return null;
      }
      if (latitude < -90.0 || latitude > 90.0) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Lat out of valid range [-90, 90]: " + latStr));
        return null;
      }

      // 5. Parse and validate longitude
      double longitude;
      if (lonStr.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Lon is missing"));
        return null;
      }
      try {
        longitude = Double.parseDouble(lonStr);
      } catch (NumberFormatException e) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Invalid Lon format: " + lonStr));
        return null;
      }
      if (longitude < -180.0 || longitude > 180.0) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Lon out of valid range [-180, 180]: " + lonStr));
        return null;
      }

      // 6. Parse CoordX
      double coordX;
      if (coordXStr.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "CoordX is missing"));
        return null;
      }
      try {
        coordX = Double.parseDouble(coordXStr);
      } catch (NumberFormatException e) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Invalid CoordX format: " + coordXStr));
        return null;
      }

      // 7. Parse CoordY
      double coordY;
      if (coordYStr.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "CoordY is missing"));
        return null;
      }
      try {
        coordY = Double.parseDouble(coordYStr);
      } catch (NumberFormatException e) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Invalid CoordY format: " + coordYStr));
        return null;
      }

      // 8. All validations passed → create immutable Station
      return new Station(id, name, latitude, longitude, coordX, coordY);

    } catch (Exception e) {
      errors.add(new ValidationError(fileName, lineNumber,
          "Unexpected error processing station: " + e.getMessage()));
      return null;
    }
  }

  public static List<Station> readStationsWithQuotedCsv(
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

        Station station = mapper.map(cols, lineNumber, errors, fileName);
        if (station != null) stations.add(station);
      }

    } finally {
      if (reader != null) reader.close();
    }

    return stations;
  }

  private static String[] parseCsvLineWithQuotes(String line, char sep) {

    if (!line.contains("\"")) {
      return line.split(String.valueOf(sep), -1);
    }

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
