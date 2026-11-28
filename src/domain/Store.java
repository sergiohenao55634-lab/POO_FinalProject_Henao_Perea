package domain;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Central class of the system.
 * Keeps the store data and the product catalog in memory, and manages the inventory rules.
 * Products are never deleted, only deactivated, to preserve sales history.
 */
public class Store implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private String location;
    private final ArrayList<Product> products;

    /**
     * Creates an empty store.
     *
     * @param name     store name, cannot be empty
     * @param location store location, cannot be empty
     */
    public Store(String name, String location) {
        validateText(name, "Store name");
        validateText(location, "Location");
        this.name = name.trim();
        this.location = location.trim();
        this.products = new ArrayList<>();
    }

    // ---------- Accessors ----------

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    /** Returns a copy of the product list, so callers cannot break the inventory. */
    public ArrayList<Product> getProducts() {
        return new ArrayList<>(products);
    }

    // ---------- Mutators ----------

    public void setName(String name) {
        validateText(name, "Store name");
        this.name = name.trim();
    }

    public void setLocation(String location) {
        validateText(location, "Location");
        this.location = location.trim();
    }

    // ---------- Product CRUD ----------

    /** Registers a product. The code must be unique. */
    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (findProductByCode(product.getCode()) != null) {
            throw new IllegalArgumentException("Product code already exists: " + product.getCode());
        }
        products.add(product);
    }

    /** Finds a product by its code, or returns null if it does not exist. */
    public Product findProductByCode(String code) {
        if (code == null) {
            return null;
        }
        for (Product product : products) {
            if (product.getCode().equalsIgnoreCase(code.trim())) {
                return product;
            }
        }
        return null;
    }

    /** Returns the products whose name contains the given text (ignoring case). */
    public ArrayList<Product> searchProductsByName(String text) {
        ArrayList<Product> result = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return result;
        }
        String search = text.trim().toLowerCase();
        for (Product product : products) {
            if (product.getName().toLowerCase().contains(search)) {
                result.add(product);
            }
        }
        return result;
    }

    /** Returns only the products that are active and have stock. */
    public ArrayList<Product> listAvailableProducts() {
        ArrayList<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (product.isAvailable()) {
                result.add(product);
            }
        }
        return result;
    }

    /** Returns the products of one category (for example "Console"). */
    public ArrayList<Product> listProductsByCategory(String category) {
        ArrayList<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (product.getCategory().equalsIgnoreCase(category)) {
                result.add(product);
            }
        }
        return result;
    }

    /** Deactivates a product instead of deleting it, keeping the sales history. */
    public void deactivateProduct(String code) {
        getExistingProduct(code).deactivate();
    }

    /** Activates a product again. */
    public void activateProduct(String code) {
        getExistingProduct(code).activate();
    }

    /** Adds units to the stock of a product. */
    public void restockProduct(String code, int quantity) {
        getExistingProduct(code).addStock(quantity);
    }

    // ---------- Reports ----------

    /** Total value of the inventory using each product's final sale price. */
    public double calculateInventoryValue() {
        double total = 0;
        for (Product product : products) {
            total += product.calculateSalePrice() * product.getStock();
        }
        return total;
    }

    // ---------- Private helpers ----------

    private Product getExistingProduct(String code) {
        Product product = findProductByCode(code);
        if (product == null) {
            throw new IllegalArgumentException("Product not found: " + code);
        }
        return product;
    }

    private static void validateText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }
}