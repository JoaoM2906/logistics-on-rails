import java.sql.*;

public class OracleConnection {
  public static void main(String[] args) {
    String host = "jdbc:oracle:thin:@db.freesql.com:1521/23ai_34ui2";
    String username = "SQL_1241343_SCHEMA_FM7PV";
    String password = "NM#17LKZ3ZbWMPCLR204VH2G575C3K";
    try {
      Connection conn = DriverManager.getConnection(host, username, password);
      System.out.println("Connected to Oracle database");
    } catch (SQLException e) {
      System.out.println("Failed to connect to Oracle database");
      e.printStackTrace();
    }
  }
}