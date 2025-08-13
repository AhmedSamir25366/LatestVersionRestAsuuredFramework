package endpoints.order;

public class OrderEndpoints {

    // Order-related endpoints
    public static final String CREATE_ORDER = "/orders";                          // Endpoint to create a new order
    public static final String GET_ALL_ORDERS = "/orders";                        // Endpoint to get all orders
    public static final String GET_ORDER_BY_ID = "/orders/{orderId}";            // Endpoint to get an order by its ID
    public static final String DELETE_ORDER = "/orders/{orderId}";                // Endpoint to delete an order by its ID
    public static final String UPDATE_ORDER = "/orders/{orderId}";                // Endpoint to update an order by its ID
    public static final String APPLY_DISCOUNT = "/orders/{orderId}/applyDiscount"; // Endpoint to apply discount to an order
}
