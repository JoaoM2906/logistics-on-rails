package transport.calc;

import transport.domain.LineSegment;

import java.sql.SQLException;
import java.util.List;

public interface RoutePlannerService {
  List<LineSegment> buildPhysicalPath(long routeId) throws SQLException;
}
