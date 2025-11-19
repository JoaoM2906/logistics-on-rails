package warehouse.Tree;

import warehouse.Domain.Point2D;
import warehouse.Domain.Station;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Node of a 2D KD-Tree.
 * Holds all stations with identical coordinates in a bucket sorted by name.
 */
public class KDNode {

  public final Point2D point;
  private final List<Station> stations;
  public KDNode left;
  public KDNode right;

  public KDNode(Station station) {
    this.point = new Point2D(station.getLatitude(), station.getLongitude());
    this.stations = new ArrayList<>();
    this.stations.add(station);
    this.left = null;
    this.right = null;
  }

  public void addStation(Station station) {
    Point2D p = new Point2D(station.getLatitude(), station.getLongitude());

    if (!point.equalsWithTolerance(p)) {
      throw new IllegalArgumentException("Station coordinates do not match node");
    }

    String newName = station.getName();
    int insertIndex = 0;

    while (insertIndex < stations.size()
        && stations.get(insertIndex).getName().compareTo(newName) < 0) {
      insertIndex++;
    }

    stations.add(insertIndex, station);
  }

  public int bucketSize() {
    return stations.size();
  }

  public List<Station> getStations() {
    return new ArrayList<Station>(stations);
  }
}