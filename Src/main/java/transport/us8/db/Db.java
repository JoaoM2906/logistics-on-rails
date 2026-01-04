package transport.us8.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Db {

    private Db() {}

    // Lê do ambiente (recomendado)
    // Exemplo DB_URL: jdbc:oracle:thin:@//host:1521/service
    public static Connection getConnection() throws SQLException {
        String url  = envOrThrow("DB_URL");
        String user = envOrThrow("DB_USER");
        String pass = envOrThrow("DB_PASS");
        return DriverManager.getConnection(url, user, pass);
    }

    private static String envOrThrow(String key) {
        String v = System.getenv(key);
        if (v == null || v.isBlank()) {
            throw new IllegalStateException("Missing environment variable: " + key);
        }
        return v;
    }
}
