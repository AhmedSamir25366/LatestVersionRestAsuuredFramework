package enums;

public enum PaymentStatus {
    PENDING("Pending"),    // Payment is in progress
    COMPLETED("Completed"), // Payment has been successfully processed
    FAILED("Failed"),       // Payment processing failed
    CANCELED("Canceled"),   // Payment was canceled by the user or system
    REFUNDED("Refunded");   // Payment was refunded back to the user

    private final String status;

    // Constructor to set the status string
    PaymentStatus(String status) {
        this.status = status;
    }

    // Getter for status
    public String getStatus() {
        return status;
    }

    // Override toString for easier logging and display
    @Override
    public String toString() {
        return status;
    }
}
