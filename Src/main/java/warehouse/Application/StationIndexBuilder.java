// src/warehouse/Application/StationIndexBuilder.java
package warehouse.Application;

import warehouse.Domain.EuropeanStation;
import warehouse.Domain.StationIndex;

import java.util.List;

public class StationIndexBuilder {

  /**
   * Constrói um StationIndex populado a partir de uma lista de Station válidas.
   */
  public StationIndex buildIndex(List<EuropeanStation> europeanStations) {
    StationIndex index = new StationIndex();
    for (EuropeanStation s : europeanStations) {
      index.addStation(s);
    }
    return index;
  }
}
