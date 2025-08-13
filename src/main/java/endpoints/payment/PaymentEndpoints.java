package endpoints.payment;

public class PaymentEndpoints {

    // Payment-related endpoints
    public static final String CREATE_PAYMENT = "/payments";  // Endpoint to create a new payment
    public static final String GET_ALL_PAYMENTS = "/payments";  // Endpoint to get all payments
    public static final String GET_PAYMENT_BY_ID = "/payments/{paymentId}";  // Endpoint to get a payment by its ID
    public static final String CANCEL_PAYMENT = "/payments/{paymentId}/cancel";  // Endpoint to cancel a payment by its ID
    public static final String REFUND_PAYMENT = "/payments/{paymentId}/refund";  // Endpoint to refund a payment by its ID
    public static final String APPLY_DISCOUNT = "/payments/{paymentId}/discount";  // Endpoint to apply a discount to a payment

    // Other Payment-related actions (if needed)
    public static final String GET_PAYMENT_METHODS = "/payments/methods";  // Endpoint to get available payment methods
}