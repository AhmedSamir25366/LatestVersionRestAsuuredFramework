package database;

public class DatabaseConfig {

    // Database configuration settings
    public static final String JDBC_URL = "jdbc:mysql://localhost:3306/nopCommerce_db"; // Replace with actual DB URL
    public static final String JDBC_USER = "root"; // Replace with actual DB user
    public static final String JDBC_PASSWORD = "root"; // Replace with actual DB password

    // Optionally, you can use this method to get the connection configuration
    public static String getJdbcUrl() {
        return JDBC_URL;
    }

    public static String getJdbcUser() {
        return JDBC_USER;
    }

    public static String getJdbcPassword() {
        return JDBC_PASSWORD;
    }
}