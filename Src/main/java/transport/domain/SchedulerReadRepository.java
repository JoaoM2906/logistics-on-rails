package transport.domain;

import transport.dto.LineSegmentDto;
import transport.dto.RailLineBetweenDto;
import transport.dto.RouteStopDto;

import java.sql.SQLException;
import java.util.List;

public interface SchedulerReadRepository {
  List<RouteStopDto> getRouteStops(long routeId) throws SQLException;
  RailLineBetweenDto getRailLineBetween(long facilityA, long facilityB) throws SQLException;
  List<LineSegmentDto> getSegmentsForRailLine(long railLineId) throws SQLException;
}
