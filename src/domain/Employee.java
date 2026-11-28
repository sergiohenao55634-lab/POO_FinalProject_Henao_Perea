package domain;

import java.io.Serializable;

/** A store employee who registers sales. */
public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String employeeId;
    private String fullName;
    private boolean active;

    public Employee(String employeeId, String fullName) {
        if (employeeId == null || employeeId.isBlank()) {
            throw new IllegalArgumentException("Employee id cannot be empty.");
        }
        validateName(fullName);
        this.employeeId = employeeId.trim();
        this.fullName = fullName.trim();
        this.active = true;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getFullName() {
        return fullName;
    }

    public boolean isActive() {
        return active;
    }

    public void setFullName(String fullName) {
        validateName(fullName);
        this.fullName = fullName.trim();
    }

    /** Deactivates the employee instead of deleting, to keep the sales history. */
    public void deactivate() {
        active = false;
    }

    /** Activates the employee again. */
    public void activate() {
        active = true;
    }

    private static void validateName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
    }

    @Override
    public String toString() {
        return employeeId + " - " + fullName + (active ? "" : " (inactive)");
    }
}