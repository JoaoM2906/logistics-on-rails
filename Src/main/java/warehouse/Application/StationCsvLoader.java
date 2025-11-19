// src/warehouse/Application/StationCsvLoader.java
package warehouse.Application;

import warehouse.Domain.Station;
import warehouse.Infrastructure.CsvReader;
import warehouse.Infrastructure.ValidationError;
import warehouse.Mappers.StationCsvMapper;

import java.io.IOException;
import java.util.List;

//Preciso de fazer Javadoc

public class StationCsvLoader {

  private final String delimiter;

  /**
   * Creates a loader with the default semicolon delimiter.
   */
  public StationCsvLoader() {
    this(",");
  }

  /**
   * Creates a loader with a custom delimiter.
   * @param delimiter
   */
  public StationCsvLoader(String delimiter) {
    this.delimiter = delimiter;
  }

  /**
   * Loads and validates stations from the given CSV file.
   * * Each line is mapped to a {@link Station} using {@link StationCsvMapper}.
   * <p>
   * Valid stations are returned in a list, while validation errors are collected
   * in the provided errors list.
   * @param filePath
   * @param errors
   * @return
   * @throws IOException
   */
  public List<Station> loadStations(String filePath, List<ValidationError> errors) throws IOException {
    // Extrair apenas o nome do ficheiro para reporting (ex.: "stations.csv")
    String fileName = filePath.substring(filePath.lastIndexOf('/') + 1);

    CsvReader<Station> reader =
        new CsvReader<>(new StationCsvMapper(), delimiter, fileName);

    return reader.readCsv(filePath, errors);
  }
}
