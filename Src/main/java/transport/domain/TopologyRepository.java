package transport.domain;

import transport.domain.LineSegment;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import oracle.jdbc.OracleTypes; // Use -10 if OracleTypes is not available

public class TopologyRepository {

    private final Connection connection;

    public TopologyRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Loads the railway network topology from the database.
     * Returns a Map where:
     * Key (Integer) = RailLine ID
     * Value (List) = List of segments that make up this line
     */
    public Map<Integer, List<LineSegment>> loadNetworkSegments() {
        Map<Integer, List<LineSegment>> network = new HashMap<>();

        String sql = "{ ? = call fn_get_network_topology() }";

        try (CallableStatement cstmt = connection.prepareCall(sql)) {
            // Register the output parameter (Cursor)
            // Use -10 if OracleTypes.CURSOR throws an error
            cstmt.registerOutParameter(1, -10);
            cstmt.execute();

            try (ResultSet rs = (ResultSet) cstmt.getObject(1)) {
                while (rs.next()) {
                    int lineId = rs.getInt("line_id");

                    // Create the Segment object
                    LineSegment seg = new LineSegment();

                    // CRITICAL: We need the ID for the Scheduler to detect conflicts
                    seg.setId(rs.getInt("segment_id"));

                    seg.setLength(rs.getDouble("length_meters"));
                    seg.setMaxSpeed(rs.getDouble("limit_speed"));

                    // Add to the list corresponding to this line
                    network.putIfAbsent(lineId, new ArrayList<>());
                    network.get(lineId).add(seg);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return network;
    }
}