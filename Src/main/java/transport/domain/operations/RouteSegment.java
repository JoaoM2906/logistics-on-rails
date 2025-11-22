
package transport.domain.operations;
import transport.domain.infrastructure.RailLine;

/**
 * Segment of a route associated with a specific rail line.
 */

public class RouteSegment {

  private final Route route;
  private final RailLine railLine;

  public RouteSegment(Route route, RailLine railLine) {
    this.route = route;
    this.railLine = railLine;
  }

  public Route getRoute() {
    return route;
  }

  public RailLine getRailLine() {
    return railLine;
  }
}
