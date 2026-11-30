import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/tradesim",
            "root",
            System.getenv("DB_PASSWORD")
        );
    }

    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Database connected successfully!");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}