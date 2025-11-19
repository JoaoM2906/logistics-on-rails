// src/warehouse/Application/StationDatabase.java
package warehouse.Application;

import warehouse.Domain.Station;
import warehouse.Domain.StationIndex;

import java.util.List;

public class StationDatabase {

  private final List<Station> stations;
  private final StationIndex stationIndex;

  public StationDatabase(List<Station> stations, StationIndex stationIndex) {
    this.stations = stations;
    this.stationIndex = stationIndex;
  }

  public List<Station> getAllStations() {
    return stations;
  }

  public StationIndex getStationIndex() {
    return stationIndex;
  }
}
