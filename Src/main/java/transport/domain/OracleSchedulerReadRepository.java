package transport.domain;

import oracle.jdbc.OracleTypes;
import transport.dto.LineSegmentDto;
import transport.dto.RailLineBetweenDto;
import transport.dto.RouteStopDto;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class OracleSchedulerReadRepository implements SchedulerReadRepository {

  private final Connection connection;

  public OracleSchedulerReadRepository(Connection connection) {
    if (connection == null) throw new IllegalArgumentException("connection must not be null");
    this.connection = connection;
  }

  @Override
  public List<RouteStopDto> getRouteStops(long routeId) throws SQLException {
    final String sql = "{ ? = call PKG_SCHEDULER_READ.fn_get_route_stops(?) }";

    try (CallableStatement cs = connection.prepareCall(sql)) {
      cs.registerOutParameter(1, OracleTypes.CURSOR);
      cs.setLong(2, routeId);
      cs.execute();

      List<RouteStopDto> stops = new ArrayList<>();

      try (ResultSet rs = (ResultSet) cs.getObject(1)) {
        while (rs.next()) {
          int seq = rs.getInt("SEQUENCE_NUMBER");
          long facilityId = rs.getLong("FACILITY_ID");

          Timestamp arrTs = rs.getTimestamp("PLANNED_ARRIVAL");
          Timestamp depTs = rs.getTimestamp("PLANNED_DEPARTURE");

          LocalDateTime arrival = arrTs != null ? arrTs.toLocalDateTime() : null;
          LocalDateTime departure = depTs != null ? depTs.toLocalDateTime() : null;

          stops.add(new RouteStopDto(seq, facilityId, arrival, departure));
        }
      }

      if (stops.isEmpty()) {
        throw new SQLException("No route stops found for routeId=" + routeId);
      }
      return stops;
    }
  }

  @Override
  public RailLineBetweenDto getRailLineBetween(long facilityA, long facilityB) throws SQLException {
    final String sql = "{ ? = call PKG_SCHEDULER_READ.fn_get_railline_between(?, ?) }";

    try (CallableStatement cs = connection.prepareCall(sql)) {
      cs.registerOutParameter(1, OracleTypes.CURSOR);
      cs.setLong(2, facilityA);
      cs.setLong(3, facilityB);
      cs.execute();

      try (ResultSet rs = (ResultSet) cs.getObject(1)) {
        if (!rs.next()) {
          throw new SQLException("No RailLine found for facilities " + facilityA + " -> " + facilityB);
        }

        long railLineId = rs.getLong("RAIL_LINE_ID");
        long origin = rs.getLong("ORIGIN_FACILITY_ID");
        long dest = rs.getLong("DESTINATION_FACILITY_ID");
        String name = rs.getString("NAME");
        long gaugeId = rs.getLong("GAUGE_ID");
        String dirRaw = rs.getString("DIR");

        RailLineBetweenDto.Direction direction =
            "REV".equalsIgnoreCase(dirRaw) ? RailLineBetweenDto.Direction.REV : RailLineBetweenDto.Direction.FWD;

        if (rs.next()) {
          throw new SQLException("Ambiguous RailLine between facilities " + facilityA + " and " + facilityB);
        }

        return new RailLineBetweenDto(railLineId, origin, dest, name, gaugeId, direction);
      }
    }
  }

  @Override
  public List<LineSegmentDto> getSegmentsForRailLine(long railLineId) throws SQLException {
    final String sql = "{ ? = call PKG_SCHEDULER_READ.fn_get_segments_for_railline(?) }";

    try (CallableStatement cs = connection.prepareCall(sql)) {
      cs.registerOutParameter(1, OracleTypes.CURSOR);
      cs.setLong(2, railLineId);
      cs.execute();

      List<LineSegmentDto> segs = new ArrayList<>();

      try (ResultSet rs = (ResultSet) cs.getObject(1)) {
        while (rs.next()) {
          long segmentId = rs.getLong("SEGMENT_ID");
          long rlId = rs.getLong("RAIL_LINE_ID");
          int seqOrder = rs.getInt("SEQUENCE_ORDER");
          double lengthMeters = rs.getDouble("LENGTH_METERS");
          double maxSpeedKmh = rs.getDouble("MAX_SPEED_KMH");
          double maxWeightTons = rs.getDouble("MAX_WEIGHT_TONS");
          boolean electrified = rs.getInt("ELECTRIFIED") == 1;
          int numTracks = rs.getInt("NUM_TRACKS");
          double sidingLen = rs.getDouble("SIDING_LENGTH_METERS");

          Double sidingPos = null;
          Object posObj = rs.getObject("SIDING_POSITION");
          if (posObj != null) {
            sidingPos = ((Number) posObj).doubleValue();
          }

          segs.add(new LineSegmentDto(
              segmentId, rlId, seqOrder,
              lengthMeters, maxSpeedKmh, maxWeightTons,
              electrified, numTracks, sidingLen, sidingPos
          ));
        }
      }

      if (segs.isEmpty()) {
        throw new SQLException("No segments found for railLineId=" + railLineId);
      }

      return segs;
    }
  }
}
