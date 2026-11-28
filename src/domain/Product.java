package domain;

import java.io.Serializable;

/**
 * Base class for every item the store sells.
 * Holds the common data (code, name, price, stock) and the stock rules.
 * Subclasses specialize the category and the final sale price.
 */
public abstract class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String code;
    private String name;
    private double price;
    private int stock;
    private boolean active;

    /**
     * Creates a valid product.
     *
     * @param code  unique product code (cannot be changed later)
     * @param name  product name
     * @param price base price, must be greater than zero
     * @param stock initial stock, cannot be negative
     */
    public Product(String code, String name, double price, int stock) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Code cannot be empty.");
        }
        validateName(name);
        validatePrice(price);
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.code = code.trim();
        this.name = name.trim();
        this.price = price;
        this.stock = stock;
        this.active = true;
    }

    // ---------- Accessors ----------

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public boolean isActive() {
        return active;
    }

    // ---------- Mutators (with validation) ----------

    public void setName(String name) {
        validateName(name);
        this.name = name.trim();
    }

    public void setPrice(double price) {
        validatePrice(price);
        this.price = price;
    }

    // ---------- Business methods ----------

    /** Returns true if the product is active and has at least one unit in stock. */
    public boolean isAvailable() {
        return active && stock > 0;
    }

    /** Adds units to the inventory. */
    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        stock += quantity;
    }

    /** Removes units from the inventory (used when a sale is made). */
    public void removeStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (quantity > stock) {
            throw new IllegalArgumentException("Not enough stock. Available: " + stock);
        }
        stock -= quantity;
    }

    /** Deactivates the product instead of deleting it, to keep sales history. */
    public void deactivate() {
        active = false;
    }

    /** Makes the product available for sale again. */
    public void activate() {
        active = true;
    }

    /**
     * Final price charged to the customer.
     * Subclasses override it to apply their own rules (polymorphism).
     */
    public double calculateSalePrice() {
        return price;
    }

    /** Category name of the product, defined by each subclass. */
    public abstract String getCategory();

    // ---------- Private helpers ----------

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
    }

    private static void validatePrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s - $%.2f - Stock: %d%s",
                code, getCategory(), name, calculateSalePrice(), stock,
                active ? "" : " (inactive)");
    }
}