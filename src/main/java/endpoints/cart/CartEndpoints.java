package endpoints.cart;

public class CartEndpoints {

    // Cart-related endpoints
    public static final String ADD_ITEM_TO_CART = "/cart/items";  // Endpoint to add an item to the cart
    public static final String REMOVE_ITEM_FROM_CART = "/cart/items/{itemId}";  // Endpoint to remove an item from the cart
    public static final String GET_CART = "/cart";  // Endpoint to get all items in the cart
    public static final String UPDATE_ITEM_QUANTITY = "/cart/items/{itemId}";  // Endpoint to update the quantity of an item in the cart
    public static final String CLEAR_CART = "/cart";  // Endpoint to clear the entire cart
    public static final String APPLY_DISCOUNT = "/cart/discounts";  // Endpoint to apply a discount or promotional code
}