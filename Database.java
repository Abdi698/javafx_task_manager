
import java.sql.*;

public class Database {
    private static final String URL = "jdbc:derby://localhost:1527/Task";
    private static final String USER = "ab";
    private static final String PASSWORD = "ab";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}