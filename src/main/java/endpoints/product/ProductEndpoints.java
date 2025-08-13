package endpoints.product;



public class ProductEndpoints {

    // Product management endpoints
    public static final String CREATE_PRODUCT = "/products";          // Endpoint for creating a product
    public static final String UPDATE_PRODUCT = "/products/{id}";     // Endpoint for updating a product by ID
    public static final String DELETE_PRODUCT = "/products/{id}";     // Endpoint for deleting a product by ID
    public static final String GET_PRODUCT_BY_ID = "/products/{id}";  // Endpoint for getting a product by ID
    public static final String GET_ALL_PRODUCTS = "/products";        // Endpoint for getting all products

}