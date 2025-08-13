package models.dtos;

public class LoginDto {

    private String email;      // Email (username)
    private String password;   // Password
    private boolean rememberMe; // Remember Me flag (optional)

    // Constructor
    public LoginDto(String email, String password) {
        this.email = email;
        this.password = password;
        this.rememberMe = false; // By default, do not remember the user
    }

    // Constructor with rememberMe option
    public LoginDto(String email, String password, boolean rememberMe) {
        this.email = email;
        this.password = password;
        this.rememberMe = rememberMe;
    }

    // Getters and Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isRememberMe() {
        return rememberMe;
    }

    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
}
