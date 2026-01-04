package transport.us8;

import transport.us8.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RoutePlanRepository {

    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    public List<RouteStepDto> findPlanForFreight(long freightId) throws Exception {

        // Derivação:
        // Freight -> Train (freight.train_id)
        // Train -> Route (train.route_id)
        // Route -> Scheduled_Route_Stop (scheduled_route_id = route_id)
        //
        // Actions (heurística simples):
        // - primeira paragem: LOAD
        // - última paragem: UNLOAD
        // - intermédias: PASS (ou WAIT se planned_departure for null)

        String sql = """
            WITH stops AS (
              SELECT
                srs.sequence_number,
                fac.name AS station_name,
                srs.planned_arrival,
                srs.planned_departure,
                f.total_weight,
                f.description,
                COUNT(*) OVER () AS total_stops
              FROM Freight f
              JOIN Train t ON t.id = f.train_id
              JOIN Scheduled_Route_Stop srs ON srs.scheduled_route_id = t.route_id
              JOIN Facility fac ON fac.id = srs.facility_id
              WHERE f.id = ?
            )
            SELECT * FROM stops
            ORDER BY sequence_number
        """;

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, freightId);

            try (ResultSet rs = ps.executeQuery()) {
                List<RouteStepDto> out = new ArrayList<>();

                while (rs.next()) {
                    long seq = rs.getLong("sequence_number");
                    long totalStops = rs.getLong("total_stops");

                    String station = rs.getString("station_name");
                    var arrival = rs.getTimestamp("planned_arrival");
                    var departure = rs.getTimestamp("planned_departure");

                    double weight = rs.getDouble("total_weight");
                    String desc = rs.getString("description");
                    String cargo = weight + "t " + (desc == null ? "" : desc);

                    String action;
                    if (seq == 1) action = "LOAD";
                    else if (seq == totalStops) action = "UNLOAD";
                    else if (departure == null) action = "WAIT";
                    else action = "PASS";

                    String time = "";
                    if (arrival != null) {
                        LocalTime lt = arrival.toLocalDateTime().toLocalTime();
                        time = lt.format(HHMM);
                    }

                    out.add(new RouteStepDto(seq, station, action, cargo, time));
                }

                return out;
            }
        }
    }
}
