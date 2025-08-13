package managers;
import configs.ConfigProvider;


public class ApiVersionManager {

    private String apiVersion;

    // Constructor that accepts the API version passed from TestBase
    public ApiVersionManager(String apiVersion) {
        this.apiVersion = apiVersion;
    }

    // Fetch the correct API version dynamically from ConfigProvider
    public String getApiVersion() {
        // Use ConfigProvider to fetch the version for the specific apiVersion
        String version = ConfigProvider.getApiVersion(apiVersion);
        if (version == null || version.isEmpty()) {
            throw new IllegalArgumentException("Invalid API version specified: " + apiVersion);
        }
        return version;
    }
}