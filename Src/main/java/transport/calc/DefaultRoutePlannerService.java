package transport.calc;

import transport.domain.LineSegment;
import transport.domain.SchedulerReadRepository;
import transport.dto.LineSegmentDto;
import transport.dto.RailLineBetweenDto;
import transport.dto.RouteStopDto;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class DefaultRoutePlannerService implements RoutePlannerService {

  private final SchedulerReadRepository repo;

  public DefaultRoutePlannerService(SchedulerReadRepository repo) {
    if (repo == null) throw new IllegalArgumentException("repo must not be null");
    this.repo = repo;
  }

  @Override
  public List<LineSegment> buildPhysicalPath(long routeId) throws SQLException {
    List<RouteStopDto> stops = repo.getRouteStops(routeId);
    if (stops.size() < 2) {
      throw new IllegalArgumentException("Route " + routeId + " must have at least 2 stops.");
    }

    List<LineSegment> path = new ArrayList<>();

    for (int i = 0; i < stops.size() - 1; i++) {
      long a = stops.get(i).getFacilityId();
      long b = stops.get(i + 1).getFacilityId();

      RailLineBetweenDto rail = repo.getRailLineBetween(a, b);
      List<LineSegmentDto> segs = repo.getSegmentsForRailLine(rail.getRailLineId());

      if (rail.getDirection() == RailLineBetweenDto.Direction.REV) {
        Collections.reverse(segs);
      }

      for (LineSegmentDto dto : segs) {
        LineSegment s = new LineSegment();
        s.setId((int) dto.getSegmentId());
        s.setLength(dto.getLengthMeters());
        s.setMaxSpeed(dto.getMaxSpeedKmh());
        s.setSidingLength(dto.getSidingLengthMeters());
        path.add(s);
      }
    }

    return path;
  }
}
