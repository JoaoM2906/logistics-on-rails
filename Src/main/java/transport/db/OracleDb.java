package transport.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class OracleDb {
    private OracleDb() {}

    public static Connection getConnection() throws SQLException {
        String host = mustEnv("DB_HOST");
        String port = mustEnv("DB_PORT");
        String service = mustEnv("DB_SERVICE");
        String user = mustEnv("DB_USER");
        String pass = mustEnv("DB_PASS");

        String url = "jdbc:oracle:thin:@//" + host + ":" + port + "/" + service;
        return DriverManager.getConnection(url, user, pass);
    }

    private static String mustEnv(String key) {
        String v = System.getenv(key);
        if (v == null || v.isBlank()) throw new IllegalStateException("Missing env var: " + key);
        return v;
    }
}
