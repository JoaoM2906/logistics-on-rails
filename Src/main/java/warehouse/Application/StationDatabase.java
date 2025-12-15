// src/warehouse/Application/StationDatabase.java
package warehouse.Application;

import warehouse.Domain.EuropeanStation;
import warehouse.Domain.StationIndex;

import java.util.List;

public class StationDatabase {

  private final List<EuropeanStation> europeanStations;
  private final StationIndex stationIndex;

  public StationDatabase(List<EuropeanStation> europeanStations, StationIndex stationIndex) {
    this.europeanStations = europeanStations;
    this.stationIndex = stationIndex;
  }

  public final List<EuropeanStation> getAllStations() {
    return europeanStations;
  }

  public final StationIndex getStationIndex() {
    return stationIndex;
  }
}
