package models.dtos;

public class CategoryDto {

    private String categoryName;    // The name of the category
    private String description;     // A short description of the category
    private String imageUrl;        // Optional: Image URL associated with the category (if any)
    private String parentCategory;  // Optional: The parent category (for sub-categories)
    private boolean isActive;       // To indicate whether the category is active or inactive
    private String createdBy;       // The user who created this category
    private String updatedBy;       // The user who last updated this category
    private long createdAt;         // Timestamp when the category was created
    private long updatedAt;         // Timestamp when the category was last updated

    // Constructor for category creation (categoryId will be null initially)
    public CategoryDto(String categoryName, String description, String imageUrl, String parentCategory,
                       boolean isActive, String createdBy, long createdAt) {
        this.categoryName = categoryName;
        this.description = description;
        this.imageUrl = imageUrl;
        this.parentCategory = parentCategory;
        this.isActive = isActive;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedBy = null;  // Initially, no updates, so it's null
        this.updatedAt = createdAt;  // Initially, created time is the same as updated time
    }

    // Getters and Setters
    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getParentCategory() {
        return parentCategory;
    }

    public void setParentCategory(String parentCategory) {
        this.parentCategory = parentCategory;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }


}
