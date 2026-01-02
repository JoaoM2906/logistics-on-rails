
package transport.domain.operations;
import transport.domain.infrastructure.RailLine;

/**
 * Segment of a route associated with a specific rail line.
 */

public class RouteSegment {

  private final Route route;
  private final RailLine railLine;
  private final int sequence;
  public RouteSegment(Route route, RailLine railLine , int sequence, int sequence1) {
    this.route = route;
    this.railLine = railLine;
    this.sequence = sequence;
  }

  public Route getRoute() {
    return route;
  }

  public RailLine getRailLine() {
    return railLine;
  }


    public int getSequence() {
        return sequence;
    }
}
