package domain;

import java.io.Serializable;

/** A store customer. A customer with sales history is deactivated instead of deleted. */
public class Customer implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String customerId;
    private String fullName;
    private String email;
    private String phone;
    private boolean active;

    /**
     * Creates a valid customer.
     *
     * @param customerId unique id (cannot be changed later)
     * @param fullName   full name, cannot be empty
     * @param email      valid email address
     * @param phone      digits only, between 7 and 15
     */
    public Customer(String customerId, String fullName, String email, String phone) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer id cannot be empty.");
        }
        this.customerId = customerId.trim();
        setFullName(fullName);
        setEmail(email);
        setPhone(phone);
        this.active = true;
    }

    // ---------- Accessors ----------

    public String getCustomerId() {
        return customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isActive() {
        return active;
    }

    // ---------- Mutators (with validation) ----------

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.trim().matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        this.email = email.trim();
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.trim().matches("\\d{7,15}")) {
            throw new IllegalArgumentException("Invalid phone number (7 to 15 digits).");
        }
        this.phone = phone.trim();
    }

    /** Deactivates the customer instead of deleting, to keep the sales history. */
    public void deactivate() {
        active = false;
    }

    /** Activates the customer again. */
    public void activate() {
        active = true;
    }

    @Override
    public String toString() {
        return customerId + " - " + fullName + " - " + email + " - " + phone
                + (active ? "" : " (inactive)");
    }
}

