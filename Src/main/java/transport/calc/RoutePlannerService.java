package transport.calc;

import transport.calc.model.PhysicalSegment;

import java.sql.SQLException;
import java.util.List;

public interface RoutePlannerService {
  List<PhysicalSegment> buildPhysicalPath(long routeId) throws SQLException;
}
