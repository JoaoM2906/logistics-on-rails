package transport.us9;

import oracle.jdbc.OracleTypes;
import transport.app.SimpleServer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for USLP09 operations: fetch stock for route and assemble trains.
 */
public class Us9Repository {
    private final Connection connection;

    public Us9Repository(Connection connection) {
        this.connection = connection;
    }

    public static class StockItem {
        public long unitId;
        public String unitName;
        public String kind; // 'loco' | 'wagon'
        public String status; // 'parked' | 'in-transit'
        public String finalDestination;
        public String station;
        public int distance;
    }

    /**
     * Calls PL/SQL function fn_get_stock_for_route(routeId) and maps results.
     */
    public List<StockItem> getStockForRoute(int routeId) throws SQLException {
        List<StockItem> out = new ArrayList<>();
        String sql = "{ ? = call fn_get_stock_for_route(?) }";

        try (CallableStatement cstmt = connection.prepareCall(sql)) {
            cstmt.registerOutParameter(1, OracleTypes.CURSOR);
            cstmt.setInt(2, routeId);
            cstmt.execute();

            try (ResultSet rs = (ResultSet) cstmt.getObject(1)) {
                while (rs.next()) {
                    StockItem it = new StockItem();
                    it.unitId = rs.getLong("unit_id");
                    it.unitName = rs.getString("unit_name");
                    it.kind = rs.getString("kind");
                    it.status = rs.getString("status");
                    it.finalDestination = rs.getString("final_destination");
                    it.station = rs.getString("station");
                    it.distance = rs.getInt("distance");
                    out.add(it);
                }
            }
        }
        return out;
    }

    /**
     * Assemble a train for the route. Creates a Train row and attaches locomotives and wagons.
     * This method implements the assembly logic in Java (instead of calling the PL/SQL procedure) to
     * avoid dependency on Oracle collection bindings in the JDBC driver.
     *
     * Transactional: will commit on success and rollback on failure.
     *
     * @return new train id
     */
    public int assembleTrain(int routeId, List<Integer> locoIds, List<Integer> wagonIds) throws SQLException {
        // Basic validation
        if ((locoIds == null || locoIds.isEmpty()) && (wagonIds == null || wagonIds.isEmpty())) {
            throw new IllegalArgumentException("No units provided to assemble");
        }

        String nextIdSql = "SELECT NVL(MAX(id), 0) + 1 AS next_id FROM Train";
        String insertTrainSql = "INSERT INTO Train (id, operator_company_id, route_id, current_status, created_at) VALUES (?, ?, ?, ?, SYSTIMESTAMP)";
        String insertTrainLoco = "INSERT INTO Train_Locomotive (train_id, locomotive_id) VALUES (?, ?)";
        String insertTrainWagon = "INSERT INTO Train_Wagon (train_id, wagon_id) VALUES (?, ?)";
        String deleteLocoParked = "DELETE FROM Locomotive_Parked WHERE locomotive_id = ?";
        String deleteWagonParked = "DELETE FROM Wagon_Parked WHERE wagon_id = ?";

        boolean oldAuto = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);

            int newId = 0;
            try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(nextIdSql)) {
                if (rs.next()) newId = rs.getInt("next_id");
            }

            try (PreparedStatement insTrain = connection.prepareStatement(insertTrainSql)) {
                insTrain.setInt(1, newId);
                insTrain.setObject(2, null); // operator_company_id
                insTrain.setInt(3, routeId);
                insTrain.setString(4, "scheduled");
                insTrain.executeUpdate();
            }

            if (locoIds != null) {
                try (PreparedStatement insL = connection.prepareStatement(insertTrainLoco);
                     PreparedStatement delLp = connection.prepareStatement(deleteLocoParked)) {
                    for (Integer loco : locoIds) {
                        insL.setInt(1, newId);
                        insL.setInt(2, loco);
                        insL.executeUpdate();

                        delLp.setInt(1, loco);
                        delLp.executeUpdate();
                    }
                }
            }

            if (wagonIds != null) {
                try (PreparedStatement insW = connection.prepareStatement(insertTrainWagon);
                     PreparedStatement delWp = connection.prepareStatement(deleteWagonParked)) {
                    for (Integer w : wagonIds) {
                        insW.setInt(1, newId);
                        insW.setInt(2, w);
                        insW.executeUpdate();

                        delWp.setInt(1, w);
                        delWp.executeUpdate();
                    }
                }
            }

            connection.commit();
            return newId;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(oldAuto);
        }
    }
}
