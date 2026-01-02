package transport.domain;

import transport.domain.TrainPhysicsData;
import oracle.jdbc.OracleTypes; // Use -10 if OracleTypes is not found

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class TrainRepository {

    private final Connection connection;

    public TrainRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Calls the PL/SQL function 'fn_get_train_physics' to retrieve mass and power.
     * Used by the PhysicsEngine to calculate acceleration and speed.
     *
     * @param trainId The ID of the train.
     * @return A TrainPhysicsData object containing total mass and power.
     */
    public TrainPhysicsData getTrainPhysicsData(int trainId) {
        String sql = "{ ? = call fn_get_train_physics(?) }";

        try (CallableStatement cstmt = connection.prepareCall(sql)) {
            // 1. Register Output Parameter (Cursor)
            // Note: If OracleTypes.CURSOR causes an error, use -10
            cstmt.registerOutParameter(1, OracleTypes.CURSOR);

            // 2. Set Input Parameter (Train ID)
            cstmt.setInt(2, trainId);

            // 3. Execute
            cstmt.execute();

            // 4. Read the ResultSet from the Cursor
            try (ResultSet rs = (ResultSet) cstmt.getObject(1)) {
                if (rs.next()) {
                    double massTons = rs.getDouble("total_mass_tons");
                    double powerKw = rs.getDouble("total_power_kw");

                    // Note: If you want to fetch max speed from DB, add it to the SQL function.
                    // For now, we assume a default physical limit (e.g., 120 km/h) or read it elsewhere.
                    double maxPhysicalSpeed = 120.0;

                    return new TrainPhysicsData(massTons, powerKw, maxPhysicalSpeed);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching train physics data: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Calls the PL/SQL function 'fn_get_train_length' to retrieve the total length.
     * Used by the TrafficScheduler to validate if the train fits in a Siding.
     *
     * @param trainId The ID of the train.
     * @return The total length in meters (Locomotives + Wagons).
     */
    public double getTrainLengthMeters(int trainId) {
        String sql = "{ ? = call fn_get_train_length(?) }";

        try (CallableStatement cstmt = connection.prepareCall(sql)) {
            // 1. Register Output Parameter (Numeric) because the function returns a NUMBER
            cstmt.registerOutParameter(1, Types.NUMERIC);

            // 2. Set Input Parameter (Train ID)
            cstmt.setInt(2, trainId);

            // 3. Execute
            cstmt.execute();

            // 4. Return the result
            return cstmt.getDouble(1);

        } catch (SQLException e) {
            System.err.println("Error fetching train length: " + e.getMessage());
            e.printStackTrace();
            return 100.0; // Fallback safe value (100 meters)
        }
    }
}