package transport.persistence;

public final class DbConfig {
    private DbConfig() {}

    public static String url() {
        return getenv("DB_URL", "jdbc:oracle:thin:@//localhost:1521/XEPDB1");
    }

    public static String user() {
        return getenv("DB_USER", "YOUR_USER");
    }

    public static String password() {
        return getenv("DB_PASS", "YOUR_PASS");
    }

    private static String getenv(String key, String def) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? def : v;
    }
}
