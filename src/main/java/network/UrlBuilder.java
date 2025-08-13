package network;
import managers.ApiVersionManager;
import managers.EnvironmentManager;




public class UrlBuilder {

    private final EnvironmentManager environmentManager;  // Environment manager to fetch base URL
    private final ApiVersionManager apiVersionManager;    // API version manager to fetch API version

    /**
     * Constructor to inject the EnvironmentManager and ApiVersionManager.
     *
     * @param environmentManager The manager responsible for providing the environment base URL
     * @param apiVersionManager  The manager responsible for providing the API version
     */
    public UrlBuilder(EnvironmentManager environmentManager, ApiVersionManager apiVersionManager) {
        this.environmentManager = environmentManager;
        this.apiVersionManager = apiVersionManager;
    }

    /**
     * Generates and returns the full URL by combining the base URL, API version, and endpoint.
     *
     * @param endpoint The specific API endpoint (e.g., "/login")
     * @return The full URL as a string (e.g., "https://api.example.com/v1/login")
     */
    public String getFullUrl(String endpoint) {
        // Get the base URL from the environment manager (e.g., dev, prod, etc.)
        String baseUrl = environmentManager.getBaseUrl();  // Base URL is dynamic based on the environment

        // Get the API version from the API version manager
        String apiVersion = apiVersionManager.getApiVersion();  // API version is dynamic based on config

        // Combine the base URL, API version, and the endpoint to form the full URL
        return baseUrl + "/" + apiVersion + endpoint;  // Example: https://api.example.com/v1/login
    }
}

