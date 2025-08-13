package configs;


public class ConfigProvider {

    // Use getInstance() to get the single instance of ConfigLoader
    private static final ConfigLoader CONFIG_LOADER = ConfigLoader.getInstance();

    // API versions dynamically pulled from properties
    public static final String API_VERSION_V1 = CONFIG_LOADER.getProperty("api.version.v1", "versions");
    public static final String API_VERSION_V2 = CONFIG_LOADER.getProperty("api.version.v2", "versions");
    public static final String API_VERSION_V3 = CONFIG_LOADER.getProperty("api.version.v3", "versions");
    public static final String API_VERSION_V4 = CONFIG_LOADER.getProperty("api.version.v4", "versions");
    public static final String API_VERSION_V5 = CONFIG_LOADER.getProperty("api.version.v5", "versions");

    // Base URLs for different environments, dynamically pulled from properties
    public static final String BASE_URL_DEV = CONFIG_LOADER.getProperty("dev.base_url", "environments");
    public static final String BASE_URL_STAGING = CONFIG_LOADER.getProperty("stag.base_url", "environments");
    public static final String BASE_URL_PROD = CONFIG_LOADER.getProperty("prod.base_url", "environments");
    public static final String BASE_URL_TESTING = CONFIG_LOADER.getProperty("test.base_url", "environments");

    // Feature flags dynamically pulled from properties
    public static final boolean ENABLE_NEW_FEATURE = Boolean.parseBoolean(CONFIG_LOADER.getProperty("feature.enable_new_feature", "flags"));
    public static final boolean ENABLE_OLD_FEATURE = Boolean.parseBoolean(CONFIG_LOADER.getProperty("feature.enable_old_feature", "flags"));

    // Retry settings dynamically pulled from properties
    public static final int RETRY_COUNT = CONFIG_LOADER.getIntProperty("retries.max_retries", "retries", 3);
    public static final int RETRY_DELAY = CONFIG_LOADER.getIntProperty("retries.delay", "retries", 2000);

    // Logging levels configuration dynamically pulled from properties
    public static final boolean LOG_INFO = Boolean.parseBoolean(CONFIG_LOADER.getProperty("logs.info", "logs"));
    public static final boolean LOG_DEBUG = Boolean.parseBoolean(CONFIG_LOADER.getProperty("logs.debug", "logs"));
    public static final boolean LOG_WARN = Boolean.parseBoolean(CONFIG_LOADER.getProperty("logs.warn", "logs"));
    public static final boolean LOG_ERROR = Boolean.parseBoolean(CONFIG_LOADER.getProperty("logs.error", "logs"));
    public static final boolean LOG_FATAL = Boolean.parseBoolean(CONFIG_LOADER.getProperty("logs.fatal", "logs"));
    public static final boolean LOG_TRACE = Boolean.parseBoolean(CONFIG_LOADER.getProperty("logs.trace", "logs"));

    // Use the getApiVersion method instead
    public static String getApiVersion(String version) {
        switch (version.toLowerCase()) {
            case "v1":
                return API_VERSION_V1;
            case "v2":
                return API_VERSION_V2;
            case "v3":
                return API_VERSION_V3;
            case "v4":
                return API_VERSION_V4;
            case "v5":
                return API_VERSION_V5;
            default:
                throw new IllegalArgumentException("Unknown API version: " + version);
        }
    }

    // Base URL for the given environment
    public static String getBaseUrl(String env) {
        switch (env.toLowerCase()) {
            case "dev":
                return BASE_URL_DEV;
            case "staging":
                return BASE_URL_STAGING;
            case "prod":
                return BASE_URL_PROD;
            case "testing":
                return BASE_URL_TESTING;
            default:
                throw new IllegalArgumentException("Unknown environment: " + env);
        }
    }

    // Feature Flags
    public static boolean isFeatureEnabled(String featureFlag) {
        // Use ConfigProvider to fetch the flag value dynamically
        String featureStatus = CONFIG_LOADER.getProperty("feature." + featureFlag, "flags");
        if (featureStatus == null || featureStatus.isEmpty()) {
            throw new IllegalArgumentException("Feature flag not found for: " + featureFlag);
        }
        return Boolean.parseBoolean(featureStatus);
    }

    // Retry configurations
    public static int getRetryCount() {
        return RETRY_COUNT;
    }

    public static int getRetryDelay() {
        return RETRY_DELAY;
    }

    // Logging Levels
    // Method to fetch the log level status based on log type (e.g., "info", "debug", etc.)
    public static boolean isLogEnabled(String logType) {
        switch (logType.toLowerCase()) {
            case "info":
                return LOG_INFO;
            case "debug":
                return LOG_DEBUG;
            case "warn":
                return LOG_WARN;
            case "error":
                return LOG_ERROR;
            case "fatal":
                return LOG_FATAL;
            case "trace":
                return LOG_TRACE;
            default:
                throw new IllegalArgumentException("Unknown log type: " + logType);
        }
    }
}
