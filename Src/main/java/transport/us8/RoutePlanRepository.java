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

        /*
         * OPÇÃO A (UX):
         * - devolve a rota inteira do TRAIN
         * - mas marca o segmento entre:
         *      Freight.starting_facility_id (LOAD)
         *      Freight.end_facility_id      (UNLOAD)
         * - fora do segmento: action = OUTSIDE (UI pinta cinzento)
         */

        String sql = """
            WITH base AS (
              SELECT
                f.id AS freight_id,
                f.total_weight,
                f.description,
                f.starting_facility_id,
                f.end_facility_id,
                t.route_id
              FROM Freight f
              JOIN Train t ON t.id = f.train_id
              WHERE f.id = ?
            ),
            stops AS (
              SELECT
                srs.sequence_number,
                srs.facility_id,
                fac.name AS station_name,
                srs.planned_arrival,
                srs.planned_departure,
                b.total_weight,
                b.description,
                b.starting_facility_id,
                b.end_facility_id,
                /* descobrir em que sequência está o start/end dentro da rota do train */
                (SELECT srs2.sequence_number
                 FROM Scheduled_Route_Stop srs2
                 WHERE srs2.scheduled_route_id = b.route_id
                   AND srs2.facility_id = b.starting_facility_id) AS start_seq,
                (SELECT srs3.sequence_number
                 FROM Scheduled_Route_Stop srs3
                 WHERE srs3.scheduled_route_id = b.route_id
                   AND srs3.facility_id = b.end_facility_id) AS end_seq
              FROM base b
              JOIN Scheduled_Route_Stop srs ON srs.scheduled_route_id = b.route_id
              JOIN Facility fac ON fac.id = srs.facility_id
            )
            SELECT *
            FROM stops
            ORDER BY sequence_number
        """;

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, freightId);

            try (ResultSet rs = ps.executeQuery()) {
                List<RouteStepDto> out = new ArrayList<>();

                Long startSeq = null;
                Long endSeq = null;

                // Primeiro pass: ler tudo para descobrir startSeq/endSeq (vem em todas as linhas mas pode ser null)
                List<Row> rows = new ArrayList<>();
                while (rs.next()) {
                    Row r = new Row();
                    r.seq = rs.getLong("sequence_number");
                    r.facilityId = rs.getLong("facility_id");
                    r.station = rs.getString("station_name");
                    r.arrival = rs.getTimestamp("planned_arrival");
                    r.departure = rs.getTimestamp("planned_departure");
                    r.weight = rs.getDouble("total_weight");
                    r.desc = rs.getString("description");
                    r.startFacilityId = rs.getLong("starting_facility_id");
                    r.endFacilityId = rs.getLong("end_facility_id");

                    long ss = rs.getLong("start_seq");
                    if (!rs.wasNull()) startSeq = ss;

                    long es = rs.getLong("end_seq");
                    if (!rs.wasNull()) endSeq = es;

                    rows.add(r);
                }

                if (rows.isEmpty()) return out;

                // Se start/end não existem na rota do train, devolve a rota inteira marcada como OUTSIDE
                if (startSeq == null || endSeq == null) {
                    for (Row r : rows) {
                        out.add(toDto(r, "OUTSIDE"));
                    }
                    return out;
                }

                long min = Math.min(startSeq, endSeq);
                long max = Math.max(startSeq, endSeq);

                for (Row r : rows) {
                    String action;

                    if (r.facilityId == r.startFacilityId) action = "LOAD";
                    else if (r.facilityId == r.endFacilityId) action = "UNLOAD";
                    else if (r.seq >= min && r.seq <= max) {
                        // dentro do segmento mas não é start/end
                        if (r.departure == null) action = "WAIT";
                        else action = "PASS";
                    } else {
                        action = "OUTSIDE";
                    }

                    out.add(toDto(r, action));
                }

                return out;
            }
        }
    }

    private RouteStepDto toDto(Row r, String action) {
        String cargo = r.weight + "t " + (r.desc == null ? "" : r.desc);

        String time = "";
        if (r.arrival != null) {
            LocalTime lt = r.arrival.toLocalDateTime().toLocalTime();
            time = lt.format(HHMM);
        }

        return new RouteStepDto(r.seq, r.station, action, cargo, time);
    }

    private static class Row {
        long seq;
        long facilityId;
        String station;
        java.sql.Timestamp arrival;
        java.sql.Timestamp departure;
        double weight;
        String desc;
        long startFacilityId;
        long endFacilityId;
    }
}
