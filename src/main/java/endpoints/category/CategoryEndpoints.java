package endpoints.category;

public class CategoryEndpoints {

    // Category-related endpoints
    public static final String CREATE_CATEGORY = "/categories";  // Endpoint to create a new category
    public static final String GET_ALL_CATEGORIES = "/categories";  // Endpoint to get all categories
    public static final String GET_CATEGORY_BY_ID = "/categories/{categoryId}";  // Endpoint to get a category by its ID
    public static final String DELETE_CATEGORY = "/categories/{categoryId}";  // Endpoint to delete a category by its ID
    public static final String UPDATE_CATEGORY = "/categories/{categoryId}";  // Endpoint to update a category by its ID
}