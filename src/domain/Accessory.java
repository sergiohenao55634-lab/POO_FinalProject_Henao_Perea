package domain;

/**
 * An accessory sold by the store (controller, headset, charger, etc.).
 * Specializes Product with accessory type, compatible platform and connection kind.
 * Accessories with a large stock get a clearance discount (overrides the sale price rule).
 */
public class Accessory extends Product {

    private static final long serialVersionUID = 1L;

    /** Stock level from which the clearance discount applies. */
    private static final int CLEARANCE_STOCK = 20;

    /** Clearance discount (10%). */
    private static final double CLEARANCE_DISCOUNT = 0.10;

    private final String type;
    private final String compatiblePlatform;
    private final boolean wireless;

    /**
     * Creates a valid accessory.
     *
     * @param code               unique product code
     * @param name               accessory name
     * @param price              base price, must be greater than zero
     * @param stock              initial stock
     * @param type               accessory type (for example Controller, Headset)
     * @param compatiblePlatform platform it works with (for example PS5, PC)
     * @param wireless           true if it connects without a cable
     */
    public Accessory(String code, String name, double price, int stock,
                     String type, String compatiblePlatform, boolean wireless) {
        super(code, name, price, stock);
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Type cannot be empty.");
        }
        if (compatiblePlatform == null || compatiblePlatform.isBlank()) {
            throw new IllegalArgumentException("Compatible platform cannot be empty.");
        }
        this.type = type.trim();
        this.compatiblePlatform = compatiblePlatform.trim();
        this.wireless = wireless;
    }

    // ---------- Accessors ----------

    public String getType() {
        return type;
    }

    public String getCompatiblePlatform() {
        return compatiblePlatform;
    }

    public boolean isWireless() {
        return wireless;
    }

    // ---------- Business methods ----------

    /** Returns true if the accessory has enough stock to be on clearance. */
    public boolean isOnClearance() {
        return getStock() >= CLEARANCE_STOCK;
    }

    /** Accessories on clearance are sold with a discount over the base price. */
    @Override
    public double calculateSalePrice() {
        if (isOnClearance()) {
            return getPrice() * (1 - CLEARANCE_DISCOUNT);
        }
        return getPrice();
    }

    @Override
    public String getCategory() {
        return "Accessory";
    }
}