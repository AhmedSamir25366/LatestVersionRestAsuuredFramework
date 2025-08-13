
package enums;

public enum AuthMethod {

    BEARER("Bearer"),
    BASIC("Basic"),
    DIGEST("Digest"),
    NTLM("NTLM"),
    OAUTH("OAuth"),
    OAUTH2("OAuth2"),
    AWS_IAM("AWS_IAM"),
    API_KEY("ApiKey");

    private final String method;

    AuthMethod(String method) {
        this.method = method;
    }

    public String getAuthMethod() {
        return method;
    }

    // Method to get the full authorization header
    public String getAuthorizationHeader(String token) {
        switch (this) {
            case BEARER:
                return this.method + " " + token;
            case BASIC:
                return this.method + " " + token; // Token should be base64 encoded username:password
            case DIGEST:
                return this.method + " " + token; // Token for digest
            case NTLM:
                return this.method + " " + token; // Token for NTLM
            case OAUTH:
                return this.method + " " + token; // OAuth Token
            case OAUTH2:
                return this.method + " " + token; // OAuth2 Token
            case AWS_IAM:
                return "AWS4-HMAC-SHA256 " + token; // AWS IAM Token Format
            case API_KEY:
                return token; // API Key is usually passed directly
            default:
                return token;
        }
    }

    @Override
    public String toString() {
        return method;
    }
}

