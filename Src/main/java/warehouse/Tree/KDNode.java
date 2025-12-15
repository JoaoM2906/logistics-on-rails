package warehouse.Tree;

import warehouse.Domain.Point2D;
import warehouse.Domain.EuropeanStation;
import java.util.ArrayList;
import java.util.List;

/**
 * Node of a 2D KD-Tree.
 * Holds all stations with identical coordinates in a bucket sorted by name.
 */
public class KDNode {

  public final Point2D point;
  private final List<EuropeanStation> europeanStations;
  public KDNode left;
  public KDNode right;

  public KDNode(EuropeanStation europeanStation) {
    this.point = new Point2D(europeanStation.getLatitude(), europeanStation.getLongitude());
    this.europeanStations = new ArrayList<>();
    this.europeanStations.add(europeanStation);
    this.left = null;
    this.right = null;
  }

  public final void addStation(EuropeanStation europeanStation) {
    Point2D p = new Point2D(europeanStation.getLatitude(), europeanStation.getLongitude());

    if (!point.equalsWithTolerance(p)) {
      throw new IllegalArgumentException("Station coordinates do not match node");
    }

    String newName = europeanStation.getName();
    int insertIndex = 0;

    while (insertIndex < europeanStations.size()
        && europeanStations.get(insertIndex).getName().compareTo(newName) < 0) {
      insertIndex++;
    }

    europeanStations.add(insertIndex, europeanStation);
  }

  public final int bucketSize() {
    return europeanStations.size();
  }

  public final List<EuropeanStation> getStations() {
    return new ArrayList<EuropeanStation>(europeanStations);
  }
}