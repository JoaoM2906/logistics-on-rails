package transport.persistence;

import oracle.jdbc.OracleTypes;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UspL08Repository {

    public static class RouteRow {
        public final long id;
        public final String name;

        public RouteRow(long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public static class FreightRow {
        public final long id;
        public final String description;
        public final long trainId;
        public final LocalDate startingDate;

        public FreightRow(long id, String description, long trainId, LocalDate startingDate) {
            this.id = id;
            this.description = description;
            this.trainId = trainId;
            this.startingDate = startingDate;
        }
    }

    public static class PlanStopRow {
        public final int seq;
        public final String stationName;
        public final String loadTxt;
        public final String unloadTxt;

        public PlanStopRow(int seq, String stationName, String loadTxt, String unloadTxt) {
            this.seq = seq;
            this.stationName = stationName;
            this.loadTxt = loadTxt;
            this.unloadTxt = unloadTxt;
        }
    }

    public List<RouteRow> fnRoutes() {
        String sql = "{ ? = call PKG_USLP08.FN_ROUTES() }";
        try (Connection con = DbConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.registerOutParameter(1, OracleTypes.CURSOR);
            cs.execute();

            List<RouteRow> out = new ArrayList<>();
            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    out.add(new RouteRow(
                            rs.getLong("ID"),
                            rs.getString("NAME")
                    ));
                }
            }
            return out;

        } catch (SQLException e) {
            throw new RuntimeException("Erro a chamar FN_ROUTES", e);
        }
    }

    public List<FreightRow> fnFreights() {
        String sql = "{ ? = call PKG_USLP08.FN_FREIGHTS() }";
        try (Connection con = DbConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.registerOutParameter(1, OracleTypes.CURSOR);
            cs.execute();

            List<FreightRow> out = new ArrayList<>();
            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    Date d = rs.getDate("STARTING_DATE");
                    LocalDate ld = (d == null) ? null : d.toLocalDate();

                    out.add(new FreightRow(
                            rs.getLong("ID"),
                            rs.getString("DESCRIPTION"),
                            rs.getLong("TRAIN_ID"),
                            ld
                    ));
                }
            }
            return out;

        } catch (SQLException e) {
            throw new RuntimeException("Erro a chamar FN_FREIGHTS", e);
        }
    }

    public List<PlanStopRow> fnPlan(long routeId, String freightIdsCsv) {
        String sql = "{ ? = call PKG_USLP08.FN_PLAN(?, ?) }";
        try (Connection con = DbConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.registerOutParameter(1, OracleTypes.CURSOR);
            cs.setLong(2, routeId);
            cs.setString(3, freightIdsCsv);
            cs.execute();

            List<PlanStopRow> out = new ArrayList<>();
            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    out.add(new PlanStopRow(
                            rs.getInt("SEQ"),
                            rs.getString("STATION_NAME"),
                            rs.getString("LOAD_TXT"),
                            rs.getString("UNLOAD_TXT")
                    ));
                }
            }
            return out;

        } catch (SQLException e) {
            throw new RuntimeException("Erro a chamar FN_PLAN", e);
        }
    }

    public void prAssignRoute(long routeId, String freightIdsCsv) {
        String sql = "{ call PKG_USLP08.PR_ASSIGN_ROUTE(?, ?) }";
        try (Connection con = DbConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setLong(1, routeId);
            cs.setString(2, freightIdsCsv);
            cs.execute();

        } catch (SQLException e) {
            throw new RuntimeException("Erro a chamar PR_ASSIGN_ROUTE", e);
        }
    }
}
