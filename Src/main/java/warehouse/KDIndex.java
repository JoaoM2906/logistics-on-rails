package warehouse;

import java.util.List;
import warehouse.Domain.EuropeanStation;
import warehouse.Domain.StationIndex;
import warehouse.Tree.KDTree2D;
import warehouse.Application.StationDatabase;

public class KDIndex {

  private KDTree2D instance;

  public KDTree2D buildFrom(StationDatabase db) {

    if (instance != null)
      return instance;

    StationIndex index = db.getStationIndex();

    List<EuropeanStation> sortedByLatitude = index.getStationsSortedByLatitude();
    List<EuropeanStation> sortedByLongitude = index.getStationsSortedByLongitude();


    instance = new KDTree2D(sortedByLatitude, sortedByLongitude);

    instance.printReport();
    return instance;
  }
}
