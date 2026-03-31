package Models;


// class cho Sản Phẩn

import java.text.NumberFormat;
import java.util.Locale;

public class Product {
    private int id;
    private String name;
    private int categoryId;
    private String storage;
    private String color;
    private double price;
    private int stock;
    private String description;
    private boolean status;
    private double discountPercent;
    private double finalPrice;

    public Product() {}

    public Product(int id, String name, int categoryId, String storage, String color,
                   double price, int stock, String description, boolean status) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
        this.storage = storage;
        this.color = color;
        this.price = price;
        this.stock = stock;
        this.description = description;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getStorage() { return storage; }
    public void setStorage(String storage) { this.storage = storage; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isStatus() { return status; }
    public void setStatus(boolean status) { this.status = status; }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        this.discountPercent = discountPercent;
    }

    public double getFinalPrice() {
        return finalPrice <= 0 ? price : finalPrice;
    }

    public void setFinalPrice(double finalPrice) {
        this.finalPrice = finalPrice;
    }

    public boolean hasActiveSale() {
        return discountPercent > 0;
    }

    private String categoryName;

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    @Override
    public String toString() {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));

        return String.format(
                "| %-3d | %-15s | %-10s | %-10s | %-15s | %-8s | %-15s | %-15s | %-5d | %-20s |",
                id,
                name,
                storage,
                color,
                formatter.format(price) + " VND",
                discountPercent > 0 ? formatter.format(discountPercent) + "%" : "-",
                formatter.format(getFinalPrice()) + " VND",
                categoryName,
                stock,
                description
        );
    }
}
