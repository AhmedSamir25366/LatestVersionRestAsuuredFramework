package managers;


public class FlagManager {

    private boolean enableNewFeature;
    private boolean enableOldFeature;

    // Constructor that accepts feature flag values
    public FlagManager(String enableNewFeature, String enableOldFeature) {
        this.enableNewFeature = Boolean.parseBoolean(enableNewFeature);
        this.enableOldFeature = Boolean.parseBoolean(enableOldFeature);
    }

    // Method to check if a specific feature flag is enabled
    public boolean isFeatureEnabled(String featureFlag) {
        if ("new_feature".equals(featureFlag)) {
            return enableNewFeature;
        }
        if ("old_feature".equals(featureFlag)) {
            return enableOldFeature;
        }
        return false;
    }

    // Example method to check if the new feature is enabled
    public boolean isNewFeatureEnabled() {
        return enableNewFeature;
    }

    // Example method to check if the old feature is enabled
    public boolean isOldFeatureEnabled() {
        return enableOldFeature;
    }
}
