package warehouse.Infrastructure;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Generic CSV reader that processes CSV files and maps rows to domain objects.
 *
 * @param <T> the type of the domain object
 */
public class CsvReader<T> {
  private final CsvMapper<T> mapper;
  private final String delimiter;
  private final String fileName;

  /**
   * Constructs a new CsvReader.
   *
   * @param mapper    the mapper to convert CSV rows to objects
   * @param delimiter the delimiter used in the CSV file (e.g., "," or ";")
   * @param fileName  the name of the CSV file
   */
  public CsvReader(CsvMapper<T> mapper, String delimiter, String fileName) {
    this.mapper = mapper;
    this.delimiter = delimiter;
    this.fileName = fileName;
  }

  /**
   * Reads a CSV file and maps its rows to a list of domain objects.
   *
   * @param filePath the path to the CSV file
   * @param errors   the list to add validation errors to
   * @return a list of mapped domain objects
   * @throws IOException if an I/O error occurs
   */
  public List<T> readCsv(String filePath, List<ValidationError> errors) throws IOException {
    List<T> result = new ArrayList<>();
    try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
      String line;
      int lineNumber = 0;
      boolean skipHeader = true;
      // Read each line of the CSV file
      while ((line = reader.readLine()) != null) {
        lineNumber++;
        if (skipHeader) {
          skipHeader = false;
          continue;
        }
        // Split the line into columns using the delimiter
        String[] columns = line.split(delimiter, -1);
        // Map the row to an object
        T entity = mapper.map(columns, lineNumber, errors, fileName);
        if (entity != null) {
          result.add(entity);
        }
      }
    }
    return result;
  }
}