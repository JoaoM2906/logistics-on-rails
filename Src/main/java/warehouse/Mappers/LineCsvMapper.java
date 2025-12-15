// src/warehouse/Mappers/LineCsvMapper.java
package warehouse.Mappers;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;

import warehouse.Domain.Line;
import warehouse.Infrastructure.CsvMapper;
import warehouse.Infrastructure.ValidationError;

/**
 * Maps rows from lines.csv into immutable {@link Line} objects.
 * <p>
 * Expected format (5 columns, comma-separated):
 * departure_stid,arrival_stid,dist,capacity,cost
 * <p>
 * Example:
 * 906,151,4.23804703059857,13,4.8085673865167555
 */
public class LineCsvMapper implements CsvMapper<Line> {

  @Override
  public Line map(String[] columns, int lineNumber, List<ValidationError> errors, String fileName) {

    // 1. Verify exact column count
    if (columns.length != 5) {
      errors.add(new ValidationError(fileName, lineNumber,
          "Expected exactly 5 columns, found " + columns.length));
      return null;
    }

    try {
      String departureIdStr = columns[0].trim();
      String arrivalIdStr   = columns[1].trim();
      String distStr        = columns[2].trim();
      String capacityStr    = columns[3].trim();
      String costStr        = columns[4].trim();

      // 2. Mandatory fields
      if (departureIdStr.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "departure_stid cannot be empty"));
        return null;
      }
      if (arrivalIdStr.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "arrival_stid cannot be empty"));
        return null;
      }
      if (distStr.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "dist is missing"));
        return null;
      }
      if (capacityStr.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "capacity is missing"));
        return null;
      }
      if (costStr.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "cost is missing"));
        return null;
      }

      // 3. Parse IDs
      int departureStationId;
      int arrivalStationId;
      try {
        departureStationId = Integer.parseInt(departureIdStr);
      } catch (NumberFormatException e) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Invalid departure_stid format: " + departureIdStr));
        return null;
      }

      try {
        arrivalStationId = Integer.parseInt(arrivalIdStr);
      } catch (NumberFormatException e) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Invalid arrival_stid format: " + arrivalIdStr));
        return null;
      }

      if (departureStationId <= 0) {
        errors.add(new ValidationError(fileName, lineNumber,
            "departure_stid must be > 0: " + departureIdStr));
        return null;
      }

      if (arrivalStationId <= 0) {
        errors.add(new ValidationError(fileName, lineNumber,
            "arrival_stid must be > 0: " + arrivalIdStr));
        return null;
      }

      // 4. Parse distance
      double distance;
      try {
        distance = Double.parseDouble(distStr);
      } catch (NumberFormatException e) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Invalid dist format: " + distStr));
        return null;
      }

      // 5. Parse capacity
      int capacity;
      try {
        capacity = Integer.parseInt(capacityStr);
      } catch (NumberFormatException e) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Invalid capacity format: " + capacityStr));
        return null;
      }

      if (capacity < 0) {
        errors.add(new ValidationError(fileName, lineNumber,
            "capacity cannot be negative: " + capacity));
        return null;
      }

      // 6. Parse cost
      double cost;
      try {
        cost = Double.parseDouble(costStr);
      } catch (NumberFormatException e) {
        errors.add(new ValidationError(fileName, lineNumber,
            "Invalid cost format: " + costStr));
        return null;
      }

      // 7. All validations passed → create immutable Line
      return new Line(departureStationId, arrivalStationId, distance, capacity, cost);

    } catch (Exception e) {
      errors.add(new ValidationError(fileName, lineNumber,
          "Unexpected error processing line: " + e.getMessage()));
      return null;
    }
  }

  public static List<Line> readLinesWithQuotedCsv(
      String csvPath, List<ValidationError> errors) throws IOException {

    List<Line> lines = new ArrayList<>();
    File file = new File(csvPath);
    String fileName = file.getName();

    LineCsvMapper mapper = new LineCsvMapper();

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

        Line ln = mapper.map(cols, lineNumber, errors, fileName);
        if (ln != null) lines.add(ln);
      }

    } finally {
      if (reader != null) reader.close();
    }

    return lines;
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
