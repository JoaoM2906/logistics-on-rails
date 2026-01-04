package transport.us8;

import transport.us8.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ConfirmRouteRepository {

    public record ConfirmResult(long freightId, long trainId, String newStatus) {}

    public ConfirmResult confirmForFreight(long freightId) throws Exception {
        // 1) descobrir o train_id do freight
        long trainId = findTrainIdForFreight(freightId);

        // 2) atualizar status do train
        String newStatus = "ROUTE_CONFIRMED";
        String upd = "UPDATE Train SET current_status = ? WHERE id = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(upd)) {

            ps.setString(1, newStatus);
            ps.setLong(2, trainId);

            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new IllegalStateException("Train not found for freightId=" + freightId);
            }
        }

        return new ConfirmResult(freightId, trainId, newStatus);
    }

    private long findTrainIdForFreight(long freightId) throws Exception {
        String sql = "SELECT train_id FROM Freight WHERE id = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, freightId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("Freight not found: id=" + freightId);
                }
                return rs.getLong("train_id");
            }
        }
    }
}
