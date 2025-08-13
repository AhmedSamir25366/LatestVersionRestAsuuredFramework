package auditlogging;
import configs.ConfigLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;


public class AuditLogger {

    private static final Logger logger = LogManager.getLogger(AuditLogger.class);

    // Reading the logs configuration from ConfigLoader
    private static final Map<String, Object> logLevels = ConfigLoader.getLogsConfig();

    // Logging methods that adhere to log levels
    public static void logInfo(String message) {
        if (logLevels != null && Boolean.TRUE.equals(logLevels.get("info"))) {
            logger.info(message);
        }
    }

    public static void logDebug(String message) {
        if (logLevels != null && Boolean.TRUE.equals(logLevels.get("debug"))) {
            logger.debug(message);
        }
    }

    public static void logWarn(String message) {
        if (logLevels != null && Boolean.TRUE.equals(logLevels.get("warn"))) {
            logger.warn(message);
        }
    }

    public static void logError(String message) {
        if (logLevels != null && Boolean.TRUE.equals(logLevels.get("error"))) {
            logger.error(message);
        }
    }

    public static void logFatal(String message) {
        if (logLevels != null && Boolean.TRUE.equals(logLevels.get("fatal"))) {
            logger.error("FATAL: " + message); // Using error for fatal logs in Log4j2
        }
    }

    public static void logTrace(String message) {
        if (logLevels != null && Boolean.TRUE.equals(logLevels.get("trace"))) {
            logger.trace(message);
        }
    }

    // Log exception with message
    public static void logError(String message, Throwable throwable) {
        if (logLevels != null && Boolean.TRUE.equals(logLevels.get("error"))) {
            logger.error(message, throwable);
        }
    }
}
