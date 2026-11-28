package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

/** Central class: keeps products, employees and sales, and applies the business rules. */
public class Store implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private String location;
    private final ArrayList<Product> products;
    private final ArrayList<Employee> employees;
    private final ArrayList<Customer> customers;
    private final ArrayList<Sale> sales;

    public Store(String name, String location) {
        validateText(name, "Store name");
        validateText(location, "Location");
        this.name = name.trim();
        this.location = location.trim();
        this.products = new ArrayList<>();
        this.employees = new ArrayList<>();
        this.customers = new ArrayList<>();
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

    /** Adds or removes stock according to the supplied delta. */
    public void adjustStock(String code, int delta) {
        Product product = getExistingProduct(code);
        if (delta > 0) {
            product.addStock(delta);
        } else if (delta < 0) {
            product.removeStock(-delta);
        }
    }

    /** Deletes a product only when it has no sales history. */
    public void removeProduct(String code) {
        Product product = getExistingProduct(code);
        for (Sale sale : sales) {
            for (SaleItem item : sale.getItems()) {
                if (item.getProduct().getCode().equalsIgnoreCase(product.getCode())) {
                    throw new IllegalArgumentException("Product cannot be deleted because it has sales history.");
                }
            }
        }
        products.remove(product);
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

    /** Activates an employee again. */
    public void activateEmployee(String employeeId) {
        Employee employee = findEmployeeById(employeeId);
        if (employee == null) {
            throw new IllegalArgumentException("Employee not found: " + employeeId);
        }
        employee.activate();
    }

    /** Deletes an employee only when it has no sales history. */
    public void removeEmployee(String employeeId) {
        Employee employee = findEmployeeById(employeeId);
        if (employee == null) {
            throw new IllegalArgumentException("Employee not found: " + employeeId);
        }
        for (Sale sale : sales) {
            if (sale.getEmployee().getEmployeeId().equalsIgnoreCase(employeeId)) {
                throw new IllegalArgumentException("Employee cannot be deleted because it has sales history.");
            }
        }
        employees.remove(employee);
    }

    // ---------- Customers ----------

    public void addCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        if (findCustomerById(customer.getCustomerId()) != null) {
            throw new IllegalArgumentException("Customer id already exists: " + customer.getCustomerId());
        }
        customers.add(customer);
    }

    public ArrayList<Customer> getCustomers() {
        return new ArrayList<>(customers);
    }

    public Customer findCustomerById(String customerId) {
        if (customerId == null) {
            return null;
        }
        for (Customer customer : customers) {
            if (customer.getCustomerId().equalsIgnoreCase(customerId.trim())) {
                return customer;
            }
        }
        return null;
    }

    public ArrayList<Customer> searchCustomersByName(String text) {
        ArrayList<Customer> result = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return result;
        }
        String search = text.trim().toLowerCase();
        for (Customer customer : customers) {
            if (customer.getFullName().toLowerCase().contains(search)) {
                result.add(customer);
            }
        }
        return result;
    }

    public void deactivateCustomer(String customerId) {
        Customer customer = getExistingCustomer(customerId);
        customer.deactivate();
    }

    public void activateCustomer(String customerId) {
        Customer customer = getExistingCustomer(customerId);
        customer.activate();
    }

    public void removeCustomer(String customerId) {
        Customer customer = getExistingCustomer(customerId);
        for (Sale sale : sales) {
            if (sale.getCustomer() != null
                    && sale.getCustomer().getCustomerId().equalsIgnoreCase(customerId)) {
                throw new IllegalArgumentException("Customer cannot be deleted because it has sales history.");
            }
        }
        customers.remove(customer);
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
        if (sale.getCustomer() != null) {
            Customer customer = findCustomerById(sale.getCustomer().getCustomerId());
            if (customer == null) {
                throw new IllegalArgumentException("The customer is not registered in this store.");
            }
            if (!customer.isActive()) {
                throw new IllegalArgumentException("The customer is inactive.");
            }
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

    /** Returns sales whose date is inside the inclusive range. */
    public ArrayList<Sale> findSalesByDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Both dates are required.");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The from date cannot be after the to date.");
        }
        ArrayList<Sale> result = new ArrayList<>();
        for (Sale sale : sales) {
            LocalDate date = sale.getDateTime().toLocalDate();
            if (!date.isBefore(from) && !date.isAfter(to)) {
                result.add(sale);
            }
        }
        return result;
    }

    /** Returns sales that contain a product whose name matches the text. */
    public ArrayList<Sale> findSalesByProductName(String text) {
        ArrayList<Sale> result = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return result;
        }
        String search = text.trim().toLowerCase();
        for (Sale sale : sales) {
            for (SaleItem item : sale.getItems()) {
                if (item.getProduct().getName().toLowerCase().contains(search)) {
                    result.add(sale);
                    break;
                }
            }
        }
        return result;
    }

    /** Counts units sold in non-cancelled sales within an inclusive date range. */
    public int calculateUnitsSold(LocalDate from, LocalDate to) {
        int units = 0;
        for (Sale sale : findSalesByDateRange(from, to)) {
            if (!sale.isCancelled()) {
                for (SaleItem item : sale.getItems()) {
                    units += item.getQuantity();
                }
            }
        }
        return units;
    }

    /** Calculates revenue from non-cancelled sales within an inclusive date range. */
    public double calculateRevenue(LocalDate from, LocalDate to) {
        double revenue = 0;
        for (Sale sale : findSalesByDateRange(from, to)) {
            if (!sale.isCancelled()) {
                revenue += sale.calculateTotal();
            }
        }
        return revenue;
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

    private Customer getExistingCustomer(String customerId) {
        Customer customer = findCustomerById(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found: " + customerId);
        }
        return customer;
    }

    private static void validateText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }
}