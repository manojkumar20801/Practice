
package Inventory;

import java.math.BigDecimal;

public class Model {

    // Product details
    private int productId;
    private String productName;
    private String category;
    private String size;
    private int quantity;
    private BigDecimal unitPrice;
    private int reorderLevel;
    private String description;

    // Category details
    private int categoryId;
    private String categoryName;
    private String categoryDescription;
    private String categoryStatus;

    public Model() {
    }

    // Product constructor
    public Model(int productId, String productName, String category,
            String size, int quantity, BigDecimal unitPrice,
            int reorderLevel, String description) {

        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.size = size;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.reorderLevel = reorderLevel;
        this.description = description;
    }

    // Product getters and setters
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    // Category getters and setters
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getCategoryDescription() { return categoryDescription; }
    public void setCategoryDescription(String categoryDescription) { this.categoryDescription = categoryDescription; }

    public String getCategoryStatus() { return categoryStatus; }
    public void setCategoryStatus(String categoryStatus) { this.categoryStatus = categoryStatus; }
}
