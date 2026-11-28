package domain;

import java.io.Serializable;
import java.util.ArrayList;

/** Central class: keeps products, employees and sales, and applies the business rules. */
public class Store implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private String location;
    private final ArrayList<Product> products;
    private final ArrayList<Employee> employees;
    private final ArrayList<Sale> sales;

    public Store(String name, String location) {
        validateText(name, "Store name");
        validateText(location, "Location");
        this.name = name.trim();
        this.location = location.trim();
        this.products = new ArrayList<>();
        this.employees = new ArrayList<>();
        this.sales = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public void setName(String name) {
        validateText(name, "Store name");
        this.name = name.trim();
    }

    public void setLocation(String location) {
        validateText(location, "Location");
        this.location = location.trim();
    }

    /** Returns a copy of the product list. */
    public ArrayList<Product> getProducts() {
        return new ArrayList<>(products);
    }

    /** Returns a copy of the employee list. */
    public ArrayList<Employee> getEmployees() {
        return new ArrayList<>(employees);
    }

    /** Returns a copy of the sales list. */
    public ArrayList<Sale> getSales() {
        return new ArrayList<>(sales);
    }

    // ---------- Products ----------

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

    /** Finds a product by code, or returns null. */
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

    /** Returns the products whose name contains the text (ignoring case). */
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

    /** Returns the active products that have stock. */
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

    /** Deactivates a product instead of deleting it. */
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

    /** Total value of the inventory at final sale prices. */
    public double calculateInventoryValue() {
        double total = 0;
        for (Product product : products) {
            total += product.calculateSalePrice() * product.getStock();
        }
        return total;
    }

    // ---------- Employees ----------

    /** Registers an employee. The id must be unique. */
    public void addEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }
        if (findEmployeeById(employee.getEmployeeId()) != null) {
            throw new IllegalArgumentException("Employee id already exists: " + employee.getEmployeeId());
        }
        employees.add(employee);
    }

    /** Finds an employee by id, or returns null. */
    public Employee findEmployeeById(String employeeId) {
        if (employeeId == null) {
            return null;
        }
        for (Employee employee : employees) {
            if (employee.getEmployeeId().equalsIgnoreCase(employeeId.trim())) {
                return employee;
            }
        }
        return null;
    }

    /** Deactivates an employee instead of deleting, to keep the sales history. */
    public void deactivateEmployee(String employeeId) {
        Employee employee = findEmployeeById(employeeId);
        if (employee == null) {
            throw new IllegalArgumentException("Employee not found: " + employeeId);
        }
        employee.deactivate();
    }

    // ---------- Sales ----------

    /** Registers a sale after checking the rules, and removes the sold units from stock. */
    public void registerSale(Sale sale) {
        if (sale == null) {
            throw new IllegalArgumentException("Sale cannot be null.");
        }
        if (findSaleById(sale.getSaleId()) != null) {
            throw new IllegalArgumentException("Sale id already exists: " + sale.getSaleId());
        }
        if (sale.isRegistered() || sale.isCancelled()) {
            throw new IllegalStateException("This sale cannot be registered.");
        }
        if (sale.getItems().isEmpty()) {
            throw new IllegalArgumentException("A sale needs at least one item.");
        }
        if (findEmployeeById(sale.getEmployee().getEmployeeId()) == null) {
            throw new IllegalArgumentException("The employee is not registered in this store.");
        }
        if (!sale.getEmployee().isActive()) {
            throw new IllegalArgumentException("The employee is inactive.");
        }
        // Check everything first so no stock is removed if a line fails
        for (SaleItem item : sale.getItems()) {
            Product product = item.getProduct();
            if (findProductByCode(product.getCode()) == null) {
                throw new IllegalArgumentException("Product not in this store: " + product.getCode());
            }
            if (!product.isActive()) {
                throw new IllegalArgumentException("Product is inactive: " + product.getCode());
            }
            if (item.getQuantity() > product.getStock()) {
                throw new IllegalArgumentException("Not enough stock for " + product.getName()
                        + ". Available: " + product.getStock());
            }
        }
        for (SaleItem item : sale.getItems()) {
            item.getProduct().removeStock(item.getQuantity());
        }
        sale.markRegistered();
        sales.add(sale);
    }

    /** Finds a sale by id, or returns null. */
    public Sale findSaleById(String saleId) {
        if (saleId == null) {
            return null;
        }
        for (Sale sale : sales) {
            if (sale.getSaleId().equalsIgnoreCase(saleId.trim())) {
                return sale;
            }
        }
        return null;
    }

    /** Cancels a sale and returns its units to stock. The sale stays in the history. */
    public void cancelSale(String saleId) {
        Sale sale = findSaleById(saleId);
        if (sale == null) {
            throw new IllegalArgumentException("Sale not found: " + saleId);
        }
        sale.cancel();
        for (SaleItem item : sale.getItems()) {
            item.getProduct().addStock(item.getQuantity());
        }
    }

    /** Total income from sales that were not cancelled. */
    public double calculateTotalRevenue() {
        double total = 0;
        for (Sale sale : sales) {
            if (!sale.isCancelled()) {
                total += sale.calculateTotal();
            }
        }
        return total;
    }

    // ---------- Helpers ----------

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