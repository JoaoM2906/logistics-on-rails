// src/warehouse/Application/StationIndexBuilder.java
package warehouse.Application;

import warehouse.Domain.Station;
import warehouse.Domain.StationIndex;

import java.util.List;

public class StationIndexBuilder {

  /**
   * Constrói um StationIndex populado a partir de uma lista de Station válidas.
   */
  public StationIndex buildIndex(List<Station> stations) {
    StationIndex index = new StationIndex();
    for (Station s : stations) {
      index.addStation(s);
    }
    return index;
  }
}
