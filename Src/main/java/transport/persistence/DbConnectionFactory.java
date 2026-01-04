package transport.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DbConnectionFactory {
    private DbConnectionFactory() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DbConfig.url(),
                DbConfig.user(),
                DbConfig.password()
        );
    }
}
