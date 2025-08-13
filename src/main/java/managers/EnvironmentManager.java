package managers;
import configs.ConfigProvider;


public class EnvironmentManager {

    private String environment;

    // Constructor that accepts the environment passed from TestBase
    public EnvironmentManager(String environment) {
        this.environment = environment;
    }

    // Fetch the correct environment configuration dynamically from ConfigProvider
    public String getBaseUrl() {
        // Use ConfigProvider to fetch the base URL for the given environment
        String baseUrl = ConfigProvider.getBaseUrl(environment);
        if (baseUrl == null || baseUrl.isEmpty()) {
            throw new IllegalArgumentException("Invalid environment specified: " + environment);
        }
        return baseUrl;
    }


}
