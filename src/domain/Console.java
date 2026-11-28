package domain;

/**
 * A gaming console sold by the store.
 * Specializes Product with brand, storage capacity and condition (new or refurbished).
 * Refurbished consoles get an automatic discount (overrides the sale price rule).
 */
public class Console extends Product {

    private static final long serialVersionUID = 1L;

    /** Discount applied to refurbished consoles (15%). */
    private static final double REFURBISHED_DISCOUNT = 0.15;

    private final String brand;
    private final int storageGb;
    private final boolean refurbished;

    /**
     * Creates a valid console.
     *
     * @param code        unique product code
     * @param name        console model name
     * @param price       base price, must be greater than zero
     * @param stock       initial stock
     * @param brand       console manufacturer (for example Sony, Nintendo)
     * @param storageGb   internal storage in GB, must be greater than zero
     * @param refurbished true if the console is refurbished, false if it is new
     */
    public Console(String code, String name, double price, int stock,
                   String brand, int storageGb, boolean refurbished) {
        super(code, name, price, stock);
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Brand cannot be empty.");
        }
        if (storageGb <= 0) {
            throw new IllegalArgumentException("Storage must be greater than zero.");
        }
        this.brand = brand.trim();
        this.storageGb = storageGb;
        this.refurbished = refurbished;
    }

    // ---------- Accessors ----------

    public String getBrand() {
        return brand;
    }

    public int getStorageGb() {
        return storageGb;
    }

    public boolean isRefurbished() {
        return refurbished;
    }

    // ---------- Business methods ----------

    /** Refurbished consoles are sold with a discount over the base price. */
    @Override
    public double calculateSalePrice() {
        if (refurbished) {
            return getPrice() * (1 - REFURBISHED_DISCOUNT);
        }
        return getPrice();
    }

    @Override
    public String getCategory() {
        return "Console";
    }

    public void start() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'start'");
    }
}