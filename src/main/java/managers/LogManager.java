package managers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogManager {

    private static final Logger logger = LoggerFactory.getLogger(LogManager.class);
    private static String logLevel = System.getProperty("logLevel", "INFO");  // Default to INFO if not set

    // Constructor to set the log level dynamically
    public LogManager(String logLevel) {
        LogManager.logLevel = logLevel;
    }

    // Default constructor
    public LogManager() {
    }

    // Method to log messages dynamically based on log level
    public static void log(String message) {
        switch (logLevel.toUpperCase()) {
            case "INFO":
                logger.info(message);
                break;
            case "DEBUG":
                logger.debug(message);
                break;
            case "WARN":
                logger.warn(message);
                break;
            case "ERROR":
                logger.error(message);
                break;
            case "FATAL":
                logger.error("FATAL: " + message);
                break;
            case "TRACE":
                logger.trace(message);
                break;
            default:
                logger.warn("Invalid log level specified: {}. Defaulting to INFO.", logLevel);
                logger.info(message);  // Default to INFO level if the level is invalid
                break;
        }
    }

    // Method to set the log level dynamically at runtime
    public static void setLogLevel(String logLevel) {
        LogManager.logLevel = logLevel;
    }

    // Method to get the test logs for a specific test method (based on method name)
    public static String getTestLogs(String testName) {
        // Retrieve test-specific logs (this could be from a log file, or other sources)
        // For simplicity, returning a mock log here. You can implement it to fetch real logs
        return "Logs for test method: " + testName;  // Replace this with actual logic
    }

    // Optionally, if needed: Method to log with parameterized messages (improved performance for large messages)
    public static void logWithArgs(String message, Object... args) {
        logger.info(message, args);  // This method logs dynamically formatted messages
    }
}
