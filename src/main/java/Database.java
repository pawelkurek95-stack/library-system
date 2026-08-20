import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class Database {

    private static final String URL = "jdbc:postgresql://localhost:5432/librarydb";
    private static final String USER = "pawel";
    private static final String PASSWORD = "password123";

    private final Connection conn;

    public Database(Connection conn) {
        this.conn = conn;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
