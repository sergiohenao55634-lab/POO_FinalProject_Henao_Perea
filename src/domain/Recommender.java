package domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Decision support. Uses the sales history to suggest what to restock and
 * which games to recommend. It only reads the store; it never changes it.
 */
public class Recommender {

    /** A product with this stock or less is considered low on stock. */
    public static final int LOW_STOCK_THRESHOLD = 5;

    /** A restock suggestion: the product, its recent sales and the units to buy. */
    public static class RestockSuggestion {
        private final Product product;
        private final int recentUnitsSold;
        private final int suggestedQuantity;

        RestockSuggestion(Product product, int recentUnitsSold, int suggestedQuantity) {
            this.product = product;
            this.recentUnitsSold = recentUnitsSold;
            this.suggestedQuantity = suggestedQuantity;
        }

        public Product getProduct() {
            return product;
        }

        public int getRecentUnitsSold() {
            return recentUnitsSold;
        }

        public int getSuggestedQuantity() {
            return suggestedQuantity;
        }

        @Override
        public String toString() {
            return String.format("[%s] %s - Stock: %d - Sold recently: %d - Suggested order: %d",
                    product.getCode(), product.getName(), product.getStock(),
                    recentUnitsSold, suggestedQuantity);
        }
    }

    private Recommender() {
        // Utility class: only static methods
    }

    // ---------- Restock ----------

    /**
     * Suggests products to restock. A product is suggested when it is active and either
     * has low stock or has sold more units in the last days than it has left.
     * The most sold products come first.
     *
     * @param days how many days back to look at sales (must be greater than zero)
     */
    public static ArrayList<RestockSuggestion> suggestRestock(Store store, int days) {
        if (days <= 0) {
            throw new IllegalArgumentException("Days must be greater than zero.");
        }
        Map<String, Integer> sold = unitsSoldByCode(store, LocalDate.now().minusDays(days));
        ArrayList<RestockSuggestion> result = new ArrayList<>();
        for (Product product : store.getProducts()) {
            if (!product.isActive()) {
                continue;
            }
            int recent = sold.getOrDefault(product.getCode(), 0);
            boolean lowStock = product.getStock() <= LOW_STOCK_THRESHOLD;
            boolean sellingFast = recent > 0 && product.getStock() < recent;
            if (lowStock || sellingFast) {
                int quantity = Math.max(1, Math.max(recent, LOW_STOCK_THRESHOLD) - product.getStock());
                result.add(new RestockSuggestion(product, recent, quantity));
            }
        }
        result.sort((a, b) -> {
            if (a.recentUnitsSold != b.recentUnitsSold) {
                return Integer.compare(b.recentUnitsSold, a.recentUnitsSold);
            }
            return Integer.compare(a.product.getStock(), b.product.getStock());
        });
        return result;
    }

    // ---------- Game recommendations ----------

    /** Platform the customer has bought the most video games for, or null if none. */
    public static String favoritePlatform(Store store, Customer customer) {
        Map<String, Integer> counts = new HashMap<>();
        for (SaleItem item : customerItems(store, customer)) {
            if (item.getProduct() instanceof VideoGame game) {
                counts.merge(game.getPlatform(), item.getQuantity(), Integer::sum);
            }
        }
        return topKey(counts);
    }

    /** Genre the customer has bought the most video games of, or null if none. */
    public static String favoriteGenre(Store store, Customer customer) {
        Map<String, Integer> counts = new HashMap<>();
        for (SaleItem item : customerItems(store, customer)) {
            if (item.getProduct() instanceof VideoGame game) {
                counts.merge(game.getGenre(), item.getQuantity(), Integer::sum);
            }
        }
        return topKey(counts);
    }

    /**
     * Recommends available games for a customer: games in the customer's favorite
     * platform or genre that the customer has not bought yet, best sellers first.
     * If the customer has no game purchases, the best selling games are returned.
     */
    public static ArrayList<VideoGame> recommendForCustomer(Store store, Customer customer, int limit) {
        String platform = favoritePlatform(store, customer);
        String genre = favoriteGenre(store, customer);
        if (platform == null && genre == null) {
            return bestSellingGames(store, limit);
        }
        ArrayList<String> alreadyBought = new ArrayList<>();
        for (SaleItem item : customerItems(store, customer)) {
            alreadyBought.add(item.getProduct().getCode());
        }
        ArrayList<VideoGame> result = new ArrayList<>();
        for (Product product : store.listAvailableProducts()) {
            if (product instanceof VideoGame game && !alreadyBought.contains(game.getCode())) {
                boolean samePlatform = platform != null && game.getPlatform().equalsIgnoreCase(platform);
                boolean sameGenre = genre != null && game.getGenre().equalsIgnoreCase(genre);
                if (samePlatform || sameGenre) {
                    result.add(game);
                }
            }
        }
        return sortAndLimit(result, unitsSoldByCode(store, null), limit);
    }

    /** Available games of a genre or platform (for example "RPG" or "PS5"), best sellers first. */
    public static ArrayList<VideoGame> recommendByGenreOrPlatform(Store store, String text, int limit) {
        ArrayList<VideoGame> result = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return result;
        }
        String search = text.trim();
        for (Product product : store.listAvailableProducts()) {
            if (product instanceof VideoGame game
                    && (game.getGenre().equalsIgnoreCase(search) || game.getPlatform().equalsIgnoreCase(search))) {
                result.add(game);
            }
        }
        return sortAndLimit(result, unitsSoldByCode(store, null), limit);
    }

    /** Available games with the most units sold overall (games never sold are left out). */
    public static ArrayList<VideoGame> bestSellingGames(Store store, int limit) {
        Map<String, Integer> sold = unitsSoldByCode(store, null);
        ArrayList<VideoGame> result = new ArrayList<>();
        for (Product product : store.listAvailableProducts()) {
            if (product instanceof VideoGame game && sold.getOrDefault(game.getCode(), 0) > 0) {
                result.add(game);
            }
        }
        return sortAndLimit(result, sold, limit);
    }

    /** Total units sold of a product in non-cancelled sales. */
    public static int totalUnitsSold(Store store, Product product) {
        return unitsSoldByCode(store, null).getOrDefault(product.getCode(), 0);
    }

    // ---------- Helpers ----------

    /** Units sold per product code in non-cancelled sales, from a date on (null = all time). */
    private static Map<String, Integer> unitsSoldByCode(Store store, LocalDate since) {
        Map<String, Integer> units = new HashMap<>();
        for (Sale sale : store.getSales()) {
            if (sale.isCancelled()) {
                continue;
            }
            if (since != null && sale.getDateTime().toLocalDate().isBefore(since)) {
                continue;
            }
            for (SaleItem item : sale.getItems()) {
                units.merge(item.getProduct().getCode(), item.getQuantity(), Integer::sum);
            }
        }
        return units;
    }

    /** All sale items bought by a customer in non-cancelled sales. */
    private static ArrayList<SaleItem> customerItems(Store store, Customer customer) {
        ArrayList<SaleItem> result = new ArrayList<>();
        for (Sale sale : store.getSales()) {
            if (!sale.isCancelled() && sale.getCustomer() != null
                    && ((Customer) sale.getCustomer()).getCustomerId().equals(customer.getCustomerId())) {
                result.addAll(sale.getItems());
            }
        }
        return result;
    }

    /** Key with the highest count, or null if the map is empty. */
    private static String topKey(Map<String, Integer> counts) {
        String best = null;
        int bestCount = 0;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > bestCount
                    || (entry.getValue() == bestCount && best != null && entry.getKey().compareTo(best) < 0)) {
                best = entry.getKey();
                bestCount = entry.getValue();
            }
        }
        return best;
    }

    private static ArrayList<VideoGame> sortAndLimit(ArrayList<VideoGame> games,
                                                     Map<String, Integer> sold, int limit) {
        games.sort((a, b) -> {
            int byUnits = Integer.compare(sold.getOrDefault(b.getCode(), 0), sold.getOrDefault(a.getCode(), 0));
            return byUnits != 0 ? byUnits : a.getName().compareToIgnoreCase(b.getName());
        });
        if (limit > 0 && games.size() > limit) {
            return new ArrayList<>(games.subList(0, limit));
        }
        return games;
    }
}
