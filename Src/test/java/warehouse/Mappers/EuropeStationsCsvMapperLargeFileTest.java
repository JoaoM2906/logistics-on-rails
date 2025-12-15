package warehouse.Mappers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import warehouse.Domain.EuropeanStation;
import warehouse.Infrastructure.ValidationError;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Large dataset test for StationCsvMapper using the real train_stations_europe.csv file.
 */
class EuropeStationsCsvMapperLargeFileTest {

  /**
   * Relative path to the CSV file used by your main program.
   * This is resolved from the project root when Maven runs tests.
   */
  private static final String CSV_PATH =
      "src/main/java/warehouse/data/stationData/train_stations_europe.csv";

  @Test
  @DisplayName("StationCsvMapper parses train_stations_europe.csv like the main program")
  void testReadStationsWithQuotedCsvOnLargeFile() throws IOException {
    List<ValidationError> errors = new ArrayList<ValidationError>();

    List<EuropeanStation> europeanStations = EuropeStationsCsvMapper.readStationsWithQuotedCsv(CSV_PATH, errors);

    assertNotNull(europeanStations, "Stations list must not be null");


    assertEquals(62142, europeanStations.size(),
        "Unexpected number of valid stations");
    assertEquals(1895, errors.size(),
        "Unexpected number of validation errors");

    EuropeanStation chateau = null;
    for (int i = 0; i < europeanStations.size(); i++) {
      EuropeanStation s = europeanStations.get(i);
      if ("Chateau-Arnoux-St-Auban".equals(s.getName())) {
        chateau = s;
        break;
      }
    }

    assertNotNull(chateau, "Chateau-Arnoux-St-Auban must be present in the dataset");
    assertEquals("FR", chateau.getCountry());
    assertEquals("('Europe/Paris',)", chateau.getTimeZone());
    assertEquals("CET", chateau.getTimeZoneGroup());

    boolean hasCity = false;
    boolean hasMainStation = false;

    for (int i = 0; i < europeanStations.size(); i++) {
      EuropeanStation s = europeanStations.get(i);
      if (s.isCity()) {
        hasCity = true;
      }
      if (s.isMainStation()) {
        hasMainStation = true;
      }
      if (hasCity && hasMainStation) {
        break;
      }
    }

    assertTrue(hasCity, "At least one station should be marked as city");
    assertTrue(hasMainStation, "At least one station should be marked as main station");
  }
}
