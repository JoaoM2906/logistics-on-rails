// src/warehouse/Application/KDIndex.java
package warehouse;

import java.util.List;
import warehouse.Domain.Station;
import warehouse.Domain.StationIndex;
import warehouse.Tree.KDTree2D;
import warehouse.Application.StationDatabase;

public class KDIndex {

  private KDTree2D instance;

  public KDTree2D buildFrom(StationDatabase db) {

    if (instance != null)
      return instance;

    StationIndex index = db.getStationIndex();

    List<Station> sortedByLatitude = index.getStationsSortedByLatitude();
    List<Station> sortedByLongitude = index.getStationsSortedByLongitude();


    instance = new KDTree2D(sortedByLatitude, sortedByLongitude);

    instance.printReport();
    return instance;
  }
}
