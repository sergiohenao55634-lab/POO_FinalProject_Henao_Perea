package domain;

import java.time.Year;

/**
 * A video game sold by the store.
 * Specializes Product with platform, genre, age rating and release year.
 * Older games get an automatic discount (overrides the sale price rule).
 */
public class VideoGame extends Product {

    private static final long serialVersionUID = 1L;

    /** Games released this many years ago or more get a discount. */
    private static final int OLD_GAME_YEARS = 5;

    /** Discount applied to old games (20%). */
    private static final double OLD_GAME_DISCOUNT = 0.20;

    private final String platform;
    private final String genre;
    private final int ageRating;
    private final int releaseYear;

    /**
     * Creates a valid video game.
     *
     * @param code        unique product code
     * @param name        game title
     * @param price       base price, must be greater than zero
     * @param stock       initial stock
     * @param platform    platform the game runs on (for example PC, PS5)
     * @param genre       game genre (for example Action, RPG)
     * @param ageRating   minimum recommended age, cannot be negative
     * @param releaseYear year the game was released
     */
    public VideoGame(String code, String name, double price, int stock,
                     String platform, String genre, int ageRating, int releaseYear) {
        super(code, name, price, stock);
        if (platform == null || platform.isBlank()) {
            throw new IllegalArgumentException("Platform cannot be empty.");
        }
        if (genre == null || genre.isBlank()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        if (ageRating < 0) {
            throw new IllegalArgumentException("Age rating cannot be negative.");
        }
        if (releaseYear < 1970 || releaseYear > Year.now().getValue()) {
            throw new IllegalArgumentException("Invalid release year.");
        }
        this.platform = platform.trim();
        this.genre = genre.trim();
        this.ageRating = ageRating;
        this.releaseYear = releaseYear;
    }

    // ---------- Accessors ----------

    public String getPlatform() {
        return platform;
    }

    public String getGenre() {
        return genre;
    }

    public int getAgeRating() {
        return ageRating;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    // ---------- Business methods ----------

    /** Returns true if the game was released OLD_GAME_YEARS years ago or more. */
    public boolean isOldGame() {
        return Year.now().getValue() - releaseYear >= OLD_GAME_YEARS;
    }

    /** Returns true if a customer of the given age can buy this game. */
    public boolean isAllowedForAge(int customerAge) {
        return customerAge >= ageRating;
    }

    /** Old games are sold with a discount over the base price. */
    @Override
    public double calculateSalePrice() {
        if (isOldGame()) {
            return getPrice() * (1 - OLD_GAME_DISCOUNT);
        }
        return getPrice();
    }

    @Override
    public String getCategory() {
        return "Video Game";
    }
}