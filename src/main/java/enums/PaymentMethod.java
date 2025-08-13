package enums;

public enum PaymentMethod {
    CREDIT_CARD("Credit Card"),
    DEBIT_CARD("Debit Card"),
    PAYPAL("PayPal"),
    BANK_ACCOUNT("Bank Account"),
    INVOICE("Invoice");

    private final String description;

    // Constructor to initialize the description of each payment method
    PaymentMethod(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
