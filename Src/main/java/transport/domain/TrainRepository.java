package transport.domain;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import oracle.jdbc.OracleTypes; // If this import fails, replace OracleTypes.CURSOR with -10

public class TrainRepository {

    private final Connection connection;

    public TrainRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Retrieves the physical data of a train using a PL/SQL function.
     * @param trainId The Train ID in the database.
     * @return Populated DTO or null if not found.
     */
    public TrainPhysicsData getTrainPhysicsData(int trainId) {
        TrainPhysicsData data = null;
        // Calls the PL/SQL function created previously
        String sql = "{ ? = call fn_get_train_physics(?) }";

        try (CallableStatement cstmt = connection.prepareCall(sql)) {

            // 1. Register the output parameter (CURSOR)
            // Use -10 if OracleTypes.CURSOR is not available in your classpath
            cstmt.registerOutParameter(1, OracleTypes.CURSOR);

            // 2. Set the input parameter (Train ID)
            cstmt.setInt(2, trainId);

            // 3. Execute
            cstmt.execute();

            // 4. Process the returned ResultSet
            try (ResultSet rs = (ResultSet) cstmt.getObject(1)) {
                if (rs != null && rs.next()) {
                    data = new TrainPhysicsData();
                    // Column names must match the SELECT inside the PL/SQL function
                    data.setTotalMassTons(rs.getDouble("total_mass_ton"));
                    data.setTotalPowerKw(rs.getDouble("total_power_kw"));
                    data.setMaxPhysicalSpeedKmh(rs.getDouble("max_physical_speed"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching data for train ID " + trainId);
            e.printStackTrace();
        }

        return data;
    }
}