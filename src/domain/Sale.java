package domain;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;

/** A sale made by an employee. It is never deleted, only cancelled. */
public class Sale implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String saleId;
    private final LocalDateTime dateTime;
    private final Employee employee;
    private final Customer customer;
    private final ArrayList<SaleItem> items;
    private boolean registered;
    private boolean cancelled;

    public Sale(String saleId, Employee employee) {
        this(saleId, employee, null);
    }

    public Sale(String saleId, Employee employee, Customer customer) {
        if (saleId == null || saleId.isBlank()) {
            throw new IllegalArgumentException("Sale id cannot be empty.");
        }
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }
        this.saleId = saleId.trim();
        this.employee = employee;
        this.customer = customer;
        this.dateTime = LocalDateTime.now();
        this.items = new ArrayList<>();
        this.registered = false;
        this.cancelled = false;
    }

    public String getSaleId() {
        return saleId;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public Employee getEmployee() {
        return employee;
    }

    /** Returns a copy of the items, so the sale cannot be changed from outside. */
    public ArrayList<SaleItem> getItems() {
        return new ArrayList<>(items);
    }

    public boolean isRegistered() {
        return registered;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    /** Adds a product line. Only allowed before the sale is registered. */
    public void addItem(Product product, int quantity) {
        if (registered || cancelled) {
            throw new IllegalStateException("This sale can no longer be modified.");
        }
        SaleItem newItem = new SaleItem(product, quantity);
        for (SaleItem item : items) {
            if (item.getProduct().getCode().equals(product.getCode())) {
                throw new IllegalArgumentException("Product already in this sale: " + product.getCode());
            }
        }
        items.add(newItem);
    }

    /** Sum of all item subtotals. */
    public double calculateTotal() {
        double total = 0;
        for (SaleItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /** Called by Store when the sale is registered. */
    void markRegistered() {
        registered = true;
    }

    /** Called by Store when the sale is cancelled. */
    void cancel() {
        if (cancelled) {
            throw new IllegalStateException("Sale already cancelled.");
        }
        cancelled = true;
    }

    @Override
    public String toString() {
        return String.format("Sale %s - %s - %s - Total: $%.2f%s",
                saleId, dateTime.toLocalDate(), employee.getFullName(), calculateTotal(),
                cancelled ? " (cancelled)" : "");
    }

    public Customer getCustomer() {
        return customer;
    }
}