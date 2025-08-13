package endpoints.search;

public class SearchEndpoints {

    // Search-related endpoints
    public static final String SEARCH_PRODUCTS = "/products/search";  // Endpoint to search for products
    public static final String SEARCH_PRODUCTS_BY_CATEGORY = "/products/search/category/{category}";  // Endpoint to search for products by category
    public static final String SEARCH_PRODUCTS_BY_NAME = "/products/search/name/{productName}";  // Endpoint to search for products by name
    public static final String SEARCH_PRODUCTS_BY_PRICE_RANGE = "/products/search/price";  // Endpoint to search for products by price range

    // You can add more search-related endpoints depending on your API design
}