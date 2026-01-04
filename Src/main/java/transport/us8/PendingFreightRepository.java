package transport.us8;

import transport.us8.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PendingFreightRepository {

    public record PendingFreightDto(
            long id,
            String client,   // operador (Company)
            String origin,
            String dest,
            double weight,
            String type,     // description
            String status    // "pending" (derivado)
    ) {}

    public List<PendingFreightDto> findLatest(int limit) throws Exception {
        // Oracle-safe: ORDER BY dentro de subquery + ROWNUM no exterior
        String sql = """
            SELECT *
            FROM (
                SELECT
                  f.id AS id,
                  c.name AS operator_name,
                  fo.name AS origin_name,
                  fd.name AS dest_name,
                  f.total_weight AS total_weight,
                  f.description AS description,
                  f.starting_date AS starting_date
                FROM Freight f
                JOIN Operator o ON o.company_id = f.operator_company_id
                JOIN Company  c ON c.id = o.company_id
                JOIN Facility fo ON fo.id = f.starting_facility_id
                JOIN Facility fd ON fd.id = f.end_facility_id
                ORDER BY f.starting_date DESC
            )
            WHERE ROWNUM <= ?
        """;

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {
                List<PendingFreightDto> out = new ArrayList<>();
                while (rs.next()) {
                    long id = rs.getLong("id");
                    String operator = rs.getString("operator_name");
                    String origin = rs.getString("origin_name");
                    String dest = rs.getString("dest_name");
                    double weight = rs.getDouble("total_weight");
                    String desc = rs.getString("description");

                    out.add(new PendingFreightDto(
                            id,
                            operator,
                            origin,
                            dest,
                            weight,
                            desc,
                            "pending"
                    ));
                }
                return out;
            }
        }
    }
}
