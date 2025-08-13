package models.dtos;


import java.util.List;

public class CartDto {

    private String userId;           // ID of the user (customer) to whom the cart belongs
    private List<CartItemDto> items; // List of items in the cart

    // Constructor for cart creation
    public CartDto(String userId, List<CartItemDto> items) {
        this.userId = userId;
        this.items = items;
    }


    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public List<CartItemDto> getItems() {
        return items;
    }

    public void setItems(List<CartItemDto> items) {
        this.items = items;
    }
}
