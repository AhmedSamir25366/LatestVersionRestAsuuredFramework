package security;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import java.util.Date;
import io.jsonwebtoken.ExpiredJwtException;





public class SecurityManager {

    // Static instance of SecurityManager for Singleton pattern
    private static SecurityManager instance;

    // ThreadLocal variables to store JWT token, userRole, and userId for each thread
    private ThreadLocal<String> jwtToken = new ThreadLocal<>();
    private ThreadLocal<String> userRole = new ThreadLocal<>();
    private ThreadLocal<String> userId = new ThreadLocal<>();

    // Private constructor to prevent instantiation from outside
    private SecurityManager() {}

    // Method to get the singleton instance of SecurityManager
    public static SecurityManager getInstance() {
        if (instance == null) {
            synchronized (SecurityManager.class) {
                if (instance == null) {
                    instance = new SecurityManager();
                }
            }
        }
        return instance;
    }

    // Method to set the JWT token after successful login
    public void setJwtToken(String token) {
        jwtToken.set(token);
    }

    // Method to set the user role
    public void setUserRole(String role) {
        userRole.set(role);
    }

    // Method to set the userId
    public void setUserId(String id) {
        userId.set(id);
    }

    // Getter for JWT token
    public String getJwtToken() {
        String token = jwtToken.get();
        if (token == null || token.isEmpty()) {
            throw new IllegalStateException("JWT token is not set.");
        }
        return token;
    }

    // Getter for user role
    public String getUserRole() {
        String role = userRole.get();
        if (role == null || role.isEmpty()) {
            throw new IllegalStateException("User role is not set.");
        }
        return role;
    }

    // Getter for userId
    public String getUserId() {
        String id = userId.get();
        if (id == null || id.isEmpty()) {
            throw new IllegalStateException("User ID is not set.");
        }
        return id;
    }

    // Method to clear all stored information (JWT, userRole, userId)
    public void clear() {
        jwtToken.remove();
        userRole.remove();
        userId.remove();
    }

    // Method to check if the JWT token is expired (without needing secret key)
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = Jwts.parser()
                    .parseClaimsJws(token) // We no longer need the secret key to check expiration
                    .getBody();

            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            return true; // Token is expired
        } catch (Exception e) {
            throw new RuntimeException("Error decoding the JWT token or checking expiration", e);
        }
    }
}
