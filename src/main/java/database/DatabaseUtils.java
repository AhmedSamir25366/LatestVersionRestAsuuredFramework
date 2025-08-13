package database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;



public class DatabaseUtils {

    // Method to establish and return a database connection
    public static Connection openConnection() throws SQLException {
        try {
            // Load and register the JDBC driver (optional, depending on JDBC version)
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Return a new connection to the database using DatabaseConfig class
            return DriverManager.getConnection(DatabaseConfig.JDBC_URL,
                    DatabaseConfig.JDBC_USER,
                    DatabaseConfig.JDBC_PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            throw new SQLException("Failed to connect to the database.", e);
        }
    }

    // Optionally, you could add a method to close connections (e.g., in a finally block after query execution)
    public static void closeConnection(Connection connection) {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
