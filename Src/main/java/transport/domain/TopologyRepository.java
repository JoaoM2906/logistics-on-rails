package transport.domain;

import transport.domain.LineSegment;
import oracle.jdbc.OracleTypes; // Use -10 if OracleTypes is not available/red

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TopologyRepository {

    private final Connection connection;

    public TopologyRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Loads the railway network topology from the database.
     * Returns a Map where:
     * Key (Integer) = RailLine ID
     * Value (List) = List of segments that make up this line, properly ordered.
     */
    public Map<Integer, List<LineSegment>> loadNetworkSegments() {
        Map<Integer, List<LineSegment>> network = new HashMap<>();

        // Calls the PL/SQL function we updated to include 'has_siding'
        String sql = "{ ? = call fn_get_network_topology() }";

        try (CallableStatement cstmt = connection.prepareCall(sql)) {

            // Register output parameter (Cursor). Use -10 if OracleTypes.CURSOR fails.
            cstmt.registerOutParameter(1, OracleTypes.CURSOR);
            cstmt.execute();

            try (ResultSet rs = (ResultSet) cstmt.getObject(1)) {
                while (rs.next()) {
                    int lineId = rs.getInt("line_id");

                    // Create the Segment object
                    LineSegment seg = new LineSegment();

                    // 1. Set Basic IDs and Metrics
                    seg.setId(rs.getInt("segment_id"));
                    seg.setLength(rs.getDouble("length_meters"));
                    seg.setMaxSpeed(rs.getDouble("limit_speed"));


                    double sLength = rs.getDouble("siding_length_meters");
                    seg.setSidingLength(sLength);

                    // 3. Add to the list corresponding to this line
                    network.putIfAbsent(lineId, new ArrayList<>());
                    network.get(lineId).add(seg);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error loading network topology. Did you update 'fn_get_network_topology' in SQL?");
        }
        return network;
    }
}