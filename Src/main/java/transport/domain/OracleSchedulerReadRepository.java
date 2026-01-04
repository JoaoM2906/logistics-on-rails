package transport.domain;

import oracle.jdbc.OracleTypes;
import transport.dto.LineSegmentDto;
import transport.dto.RailLineBetweenDto;
import transport.dto.RouteStopDto;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class OracleSchedulerReadRepository implements SchedulerReadRepository {

  private final Connection connection;

  private enum DebugMode { OFF, ONCE, ALWAYS }
  private static final DebugMode DEBUG_COLUMNS = DebugMode.OFF;
  private static boolean printedCols = false;

  private final ConcurrentMap<Long, RailLineEndpoints> railLineEndpointsCache = new ConcurrentHashMap<>();

  private static final class RailLineEndpoints {
    private final long originFacilityId;
    private final long destinationFacilityId;

    private RailLineEndpoints(long originFacilityId, long destinationFacilityId) {
      this.originFacilityId = originFacilityId;
      this.destinationFacilityId = destinationFacilityId;
    }
  }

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
        debugColumns(rs);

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

      if (stops.isEmpty()) throw new SQLException("No route stops found for routeId=" + routeId);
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

        debugColumns(rs);

        long railLineId = getLongAny(rs, "RAIL_LINE_ID", "RAILLINE_ID", "LINE_ID");
        long origin = getLongAny(rs, "ORIGIN_FACILITY_ID", "ORIGIN_ID", "ORIGIN");
        long dest = getLongAny(rs, "DESTINATION_FACILITY_ID", "DESTINATION_ID", "DESTINATION");
        String name = getStringAny(rs, "NAME", "RAILLINE_NAME");
        long gaugeId = getLongAny(rs, "GAUGE_ID", "GAUGE");

        String dirRaw = getStringAny(rs, "DIR", "DIRECTION");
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

    RailLineEndpoints endpoints = loadRailLineEndpoints(railLineId);

    try (CallableStatement cs = connection.prepareCall(sql)) {
      cs.registerOutParameter(1, OracleTypes.CURSOR);
      cs.setLong(2, railLineId);
      cs.execute();

      List<LineSegmentDto> segs = new ArrayList<>();

      try (ResultSet rs = (ResultSet) cs.getObject(1)) {
        debugColumns(rs);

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
              segmentId,
              rlId,
              seqOrder,
              endpoints.originFacilityId,
              endpoints.destinationFacilityId,
              lengthMeters,
              maxSpeedKmh,
              maxWeightTons,
              electrified,
              numTracks,
              sidingLen,
              sidingPos
          ));
        }
      }

      if (segs.isEmpty()) throw new SQLException("No segments found for railLineId=" + railLineId);
      return segs;
    }
  }

  private RailLineEndpoints loadRailLineEndpoints(long railLineId) throws SQLException {
    RailLineEndpoints cached = railLineEndpointsCache.get(railLineId);
    if (cached != null) return cached;

    // ✅ Ajusta nomes se o teu schema for diferente
    final String sql =
        "SELECT ORIGIN_FACILITY_ID, DESTINATION_FACILITY_ID " +
            "FROM RAIlLINE " +
            "WHERE ID = ?";

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setLong(1, railLineId);

      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) {
          throw new SQLException("RailLine not found for railLineId=" + railLineId + " (cannot determine endpoints)");
        }

        long origin = rs.getLong("ORIGIN_FACILITY_ID");
        long dest = rs.getLong("DESTINATION_FACILITY_ID");

        RailLineEndpoints endpoints = new RailLineEndpoints(origin, dest);
        railLineEndpointsCache.putIfAbsent(railLineId, endpoints);
        return endpoints;
      }
    }
  }

  private static String getStringAny(ResultSet rs, String... candidates) throws SQLException {
    for (String c : candidates) {
      try {
        int idx = rs.findColumn(c);
        return rs.getString(idx);
      } catch (SQLException ignored) {}
    }
    throw new SQLException("None of the candidate columns exist: " + String.join(", ", candidates));
  }

  private static long getLongAny(ResultSet rs, String... candidates) throws SQLException {
    for (String c : candidates) {
      try {
        int idx = rs.findColumn(c);
        long v = rs.getLong(idx);
        if (rs.wasNull()) return 0L;
        return v;
      } catch (SQLException ignored) {}
    }
    throw new SQLException("None of the candidate columns exist: " + String.join(", ", candidates));
  }

  private static void debugColumns(ResultSet rs) throws SQLException {
    if (DEBUG_COLUMNS == DebugMode.OFF) return;
    if (DEBUG_COLUMNS == DebugMode.ONCE && printedCols) return;

    ResultSetMetaData md = rs.getMetaData();
    int cols = md.getColumnCount();
    System.out.println(">>> ResultSet columns:");
    for (int i = 1; i <= cols; i++) {
      System.out.println("  - " + i + ": " + md.getColumnLabel(i));
    }
    printedCols = true;
  }
}
