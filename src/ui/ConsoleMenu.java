package ui;

import data.CsvExporter;
import data.FileManager;
import domain.Accessory;
import domain.Console;
import domain.Customer;
import domain.Employee;
import domain.Product;
import domain.Recommender;
import domain.Sale;
import domain.SaleItem;
import domain.Store;
import domain.VideoGame;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Text menu used by the store employees. It only talks to the user and calls the domain classes. */
public class ConsoleMenu {

    /** Thrown when the input ends (for example Ctrl+D), so the menu can close cleanly. */
    private static class InputEndedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private Store store;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(Store store) {
        this.store = store;
    }

    /** The current store (it changes when the user loads a file). */
    public Store getStore() {
        return store;
    }

    // =====================================================================
    // Main menu
    // =====================================================================

    /** Runs the main loop until the user chooses to exit. */
    public void start() {
        System.out.println("=== " + store.getName() + " (" + store.getLocation() + ") ===");
        try {
            boolean running = true;
            while (running) {
                System.out.println();
                System.out.println("--- MAIN MENU ---");
                System.out.println("1. Products");
                System.out.println("2. Employees");
                System.out.println("3. Customers");
                System.out.println("4. Sales");
                System.out.println("5. Listings and reports");
                System.out.println("6. Recommendations");
                System.out.println("7. Save / Load");
                System.out.println("8. Export CSV");
                System.out.println("0. Exit");
                switch (readInt("Choose an option: ")) {
                    case 1 -> productsMenu();
                    case 2 -> employeesMenu();
                    case 3 -> customersMenu();
                    case 4 -> salesMenu();
                    case 5 -> reportsMenu();
                    case 6 -> recommendationsMenu();
                    case 7 -> saveLoadMenu();
                    case 8 -> exportMenu();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            }
            System.out.println("Goodbye!");
        } catch (InputEndedException e) {
            System.out.println();
            System.out.println("Input closed. Goodbye!");
        }
    }

    /** Runs one action and shows the message of any validation error instead of crashing. */
    private void safely(Runnable action) {
        try {
            action.run();
        } catch (InputEndedException e) {
            throw e;
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // =====================================================================
    // Products
    // =====================================================================

    private void productsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- PRODUCTS ---");
            System.out.println("1. Register product");
            System.out.println("2. List catalog");
            System.out.println("3. Find by exact code");
            System.out.println("4. Search by title (partial)");
            System.out.println("5. Filter by category and availability");
            System.out.println("6. Edit product (name / price)");
            System.out.println("7. Register stock entry");
            System.out.println("8. Adjust stock (+ / -)");
            System.out.println("9. Deactivate / activate product");
            System.out.println("10. Delete product (only without sales history)");
            System.out.println("0. Back");
            switch (readInt("Choose an option: ")) {
                case 1 -> safely(this::addProduct);
                case 2 -> safely(this::listCatalog);
                case 3 -> safely(this::findProductByCode);
                case 4 -> safely(this::searchProductsByName);
                case 5 -> safely(this::filterProducts);
                case 6 -> safely(this::editProduct);
                case 7 -> safely(this::restockProduct);
                case 8 -> safely(this::adjustStock);
                case 9 -> safely(this::toggleProduct);
                case 10 -> safely(this::deleteProduct);
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addProduct() {
        System.out.println("Product type: 1) Video game  2) Console  3) Accessory");
        int type = readInt("Type: ");
        if (type < 1 || type > 3) {
            throw new IllegalArgumentException("Invalid product type.");
        }
        String code = readLine("Code: ");
        String name = readLine("Name: ");
        double price = readDouble("Base price: ");
        int stock = readInt("Initial stock: ");
        Product product;
        if (type == 1) {
            String platform = readLine("Platform (for example PC, PS5): ");
            String genre = readLine("Genre (for example Action, RPG): ");
            int ageRating = readInt("Age rating: ");
            int releaseYear = readInt("Release year: ");
            product = new VideoGame(code, name, price, stock, platform, genre, ageRating, releaseYear);
        } else if (type == 2) {
            String brand = readLine("Brand: ");
            int storageGb = readInt("Storage (GB): ");
            boolean refurbished = readYesNo("Refurbished?");
            product = new Console(code, name, price, stock, brand, storageGb, refurbished);
        } else {
            String accessoryType = readLine("Accessory type (for example Controller): ");
            String platform = readLine("Compatible platform: ");
            boolean wireless = readYesNo("Wireless?");
            product = new Accessory(code, name, price, stock, accessoryType, platform, wireless);
        }
        store.addProduct(product);
        System.out.println("Product registered: " + product);
    }

    /**
     * Polymorphism: the loop only knows Product, but getCategory() and
     * calculateSalePrice() run the version of each subclass at runtime.
     */
    private void listCatalog() {
        printProducts(store.getProducts());
    }

    private void printProducts(ArrayList<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        System.out.printf("%-8s %-11s %-26s %10s %10s %6s%n",
                "CODE", "CATEGORY", "NAME", "BASE", "SALE", "STOCK");
        for (Product product : products) {
            System.out.printf("%-8s %-11s %-26s %10.2f %10.2f %6d%s%n",
                    product.getCode(), product.getCategory(), product.getName(),
                    product.getPrice(), product.calculateSalePrice(), product.getStock(),
                    product.isActive() ? "" : "  (inactive)");
            System.out.println("         " + describeDetails(product));
        }
        System.out.println(products.size() + " product(s).");
    }

    /** Shows the data that only some subclasses have. */
    private String describeDetails(Product product) {
        if (product instanceof VideoGame game) {
            return "Platform: " + game.getPlatform() + " | Genre: " + game.getGenre()
                    + " | Age: " + game.getAgeRating() + "+ | Year: " + game.getReleaseYear()
                    + (game.isOldGame() ? " | old game discount" : "");
        }
        if (product instanceof Console console) {
            return "Brand: " + console.getBrand() + " | Storage: " + console.getStorageGb() + " GB | "
                    + (console.isRefurbished() ? "Refurbished" : "New");
        }
        if (product instanceof Accessory accessory) {
            return "Type: " + accessory.getType() + " | Platform: " + accessory.getCompatiblePlatform()
                    + " | " + (accessory.isWireless() ? "Wireless" : "Wired")
                    + (accessory.isOnClearance() ? " | clearance discount" : "");
        }
        return "";
    }

    private void findProductByCode() {
        Product product = store.findProductByCode(readLine("Code: "));
        if (product == null) {
            System.out.println("No product found with that code.");
        } else {
            printProducts(new ArrayList<>(java.util.List.of(product)));
        }
    }

    private void searchProductsByName() {
        printProducts(store.searchProductsByName(readLine("Part of the title: ")));
    }

    private void filterProducts() {
        System.out.println("Category: 1) All  2) Video Game  3) Console  4) Accessory");
        int option = readInt("Category: ");
        ArrayList<Product> base;
        switch (option) {
            case 1 -> base = store.getProducts();
            case 2 -> base = store.listProductsByCategory("Video Game");
            case 3 -> base = store.listProductsByCategory("Console");
            case 4 -> base = store.listProductsByCategory("Accessory");
            default -> throw new IllegalArgumentException("Invalid category.");
        }
        boolean onlyAvailable = readYesNo("Only available products (active and in stock)?");
        ArrayList<Product> result = new ArrayList<>();
        for (Product product : base) {
            if (!onlyAvailable || product.isAvailable()) {
                result.add(product);
            }
        }
        printProducts(result);
    }

    private void editProduct() {
        Product product = findExistingProduct(readLine("Code of the product to edit: "));
        System.out.println("Current: " + product);
        String name = readLine("New name (blank = keep): ");
        String priceText = readLine("New base price (blank = keep): ");
        if (!name.isEmpty()) {
            product.setName(name);
        }
        if (!priceText.isEmpty()) {
            product.setPrice(parseDouble(priceText));
        }
        System.out.println("Updated: " + product);
    }

    private void restockProduct() {
        String code = readLine("Code: ");
        int quantity = readInt("Units received: ");
        store.restockProduct(code, quantity);
        System.out.println("Stock updated: " + findExistingProduct(code));
    }

    private void adjustStock() {
        String code = readLine("Code: ");
        int delta = readInt("Adjustment (positive adds, negative removes): ");
        store.adjustStock(code, delta);
        System.out.println("Stock updated: " + findExistingProduct(code));
    }

    private void toggleProduct() {
        String code = readLine("Code: ");
        Product product = findExistingProduct(code);
        if (product.isActive()) {
            store.deactivateProduct(code);
            System.out.println("Product deactivated (it stays in the history).");
        } else {
            store.activateProduct(code);
            System.out.println("Product activated.");
        }
    }

    private void deleteProduct() {
        String code = readLine("Code: ");
        findExistingProduct(code);
        if (readYesNo("Delete permanently?")) {
            store.removeProduct(code);
            System.out.println("Product deleted.");
        }
    }

    private Product findExistingProduct(String code) {
        Product product = store.findProductByCode(code);
        if (product == null) {
            throw new IllegalArgumentException("Product not found: " + code);
        }
        return product;
    }

    // =====================================================================
    // Employees
    // =====================================================================

    private void employeesMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- EMPLOYEES ---");
            System.out.println("1. Register employee");
            System.out.println("2. List employees");
            System.out.println("3. Find by id");
            System.out.println("4. Edit name");
            System.out.println("5. Deactivate / activate employee");
            System.out.println("6. Delete employee (only without sales history)");
            System.out.println("0. Back");
            switch (readInt("Choose an option: ")) {
                case 1 -> safely(this::addEmployee);
                case 2 -> safely(this::listEmployees);
                case 3 -> safely(this::findEmployee);
                case 4 -> safely(this::editEmployee);
                case 5 -> safely(this::toggleEmployee);
                case 6 -> safely(this::deleteEmployee);
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addEmployee() {
        Employee employee = new Employee(readLine("Employee id: "), readLine("Full name: "));
        store.addEmployee(employee);
        System.out.println("Employee registered: " + employee);
    }

    private void listEmployees() {
        ArrayList<Employee> employees = store.getEmployees();
        if (employees.isEmpty()) {
            System.out.println("No employees registered.");
            return;
        }
        for (Employee employee : employees) {
            System.out.println(employee);
        }
    }

    private void findEmployee() {
        Employee employee = store.findEmployeeById(readLine("Employee id: "));
        System.out.println(employee == null ? "No employee found with that id." : employee.toString());
    }

    private void editEmployee() {
        Employee employee = findExistingEmployee(readLine("Employee id: "));
        employee.setFullName(readLine("New full name: "));
        System.out.println("Updated: " + employee);
    }

    private void toggleEmployee() {
        String id = readLine("Employee id: ");
        Employee employee = findExistingEmployee(id);
        if (employee.isActive()) {
            store.deactivateEmployee(id);
            System.out.println("Employee deactivated (the sales history is kept).");
        } else {
            employee.activate();
            System.out.println("Employee activated.");
        }
    }

    private void deleteEmployee() {
        String id = readLine("Employee id: ");
        findExistingEmployee(id);
        if (readYesNo("Delete permanently?")) {
            store.removeEmployee(id);
            System.out.println("Employee deleted.");
        }
    }

    private Employee findExistingEmployee(String id) {
        Employee employee = store.findEmployeeById(id);
        if (employee == null) {
            throw new IllegalArgumentException("Employee not found: " + id);
        }
        return employee;
    }

    // =====================================================================
    // Customers
    // =====================================================================

    private void customersMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- CUSTOMERS ---");
            System.out.println("1. Register customer");
            System.out.println("2. List customers");
            System.out.println("3. Find by id");
            System.out.println("4. Search by name (partial)");
            System.out.println("5. Edit customer");
            System.out.println("6. Deactivate / activate customer");
            System.out.println("7. Delete customer (only without sales history)");
            System.out.println("0. Back");
            switch (readInt("Choose an option: ")) {
                case 1 -> safely(this::addCustomer);
                case 2 -> safely(this::listCustomers);
                case 3 -> safely(this::findCustomer);
                case 4 -> safely(this::searchCustomers);
                case 5 -> safely(this::editCustomer);
                case 6 -> safely(this::toggleCustomer);
                case 7 -> safely(this::deleteCustomer);
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addCustomer() {
        Customer customer = new Customer(readLine("Customer id: "), readLine("Full name: "),
                readLine("Email: "), readLine("Phone (digits only): "));
        store.addCustomer(customer);
        System.out.println("Customer registered: " + customer);
    }

    private void listCustomers() {
        printCustomers(store.getCustomers());
    }

    private void printCustomers(ArrayList<Customer> customers) {
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        for (Customer customer : customers) {
            System.out.println(customer);
        }
    }

    private void findCustomer() {
        Customer customer = store.findCustomerById(readLine("Customer id: "));
        System.out.println(customer == null ? "No customer found with that id." : customer.toString());
    }

    private void searchCustomers() {
        printCustomers(store.searchCustomersByName(readLine("Part of the name: ")));
    }

    private void editCustomer() {
        Customer customer = findExistingCustomer(readLine("Customer id: "));
        System.out.println("Current: " + customer);
        String name = readLine("New name (blank = keep): ");
        String email = readLine("New email (blank = keep): ");
        String phone = readLine("New phone (blank = keep): ");
        if (!name.isEmpty()) {
            customer.setFullName(name);
        }
        if (!email.isEmpty()) {
            customer.setEmail(email);
        }
        if (!phone.isEmpty()) {
            customer.setPhone(phone);
        }
        System.out.println("Updated: " + customer);
    }

    private void toggleCustomer() {
        String id = readLine("Customer id: ");
        Customer customer = findExistingCustomer(id);
        if (customer.isActive()) {
            store.deactivateCustomer(id);
            System.out.println("Customer deactivated (the sales history is kept).");
        } else {
            store.activateCustomer(id);
            System.out.println("Customer activated.");
        }
    }

    private void deleteCustomer() {
        String id = readLine("Customer id: ");
        findExistingCustomer(id);
        if (readYesNo("Delete permanently?")) {
            store.removeCustomer(id);
            System.out.println("Customer deleted.");
        }
    }

    private Customer findExistingCustomer(String id) {
        Customer customer = store.findCustomerById(id);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found: " + id);
        }
        return customer;
    }

    // =====================================================================
    // Sales
    // =====================================================================

    private void salesMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- SALES ---");
            System.out.println("1. Register sale");
            System.out.println("2. Cancel sale");
            System.out.println("3. List sales history");
            System.out.println("4. View sale detail");
            System.out.println("5. Search sales by date range");
            System.out.println("6. Search sales by title");
            System.out.println("0. Back");
            switch (readInt("Choose an option: ")) {
                case 1 -> safely(this::registerSale);
                case 2 -> safely(this::cancelSale);
                case 3 -> safely(() -> printSales(store.getSales()));
                case 4 -> safely(this::viewSale);
                case 5 -> safely(this::searchSalesByDate);
                case 6 -> safely(this::searchSalesByTitle);
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void registerSale() {
        Employee employee = findExistingEmployee(readLine("Employee id: "));
        String customerId = readLine("Customer id (blank = anonymous buyer): ");
        Customer customer = customerId.isEmpty() ? null : findExistingCustomer(customerId);

        Sale sale = new Sale(nextSaleId(), employee, customer);
        System.out.println("New sale " + sale.getSaleId() + ". Add products (blank code to finish).");
        while (true) {
            String code = readLine("Product code: ");
            if (code.isEmpty()) {
                break;
            }
            Product product = store.findProductByCode(code);
            if (product == null) {
                System.out.println("Product not found.");
                continue;
            }
            if (!product.isActive()) {
                System.out.println("That product is inactive and cannot be sold.");
                continue;
            }
            System.out.println(product.getName() + " - $" + String.format("%.2f", product.calculateSalePrice())
                    + " - available: " + product.getStock());
            int quantity = readInt("Quantity: ");
            if (quantity > product.getStock()) {
                System.out.println("Not enough stock. Available: " + product.getStock());
                continue;
            }
            try {
                sale.addItem(product, quantity);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        if (sale.getItems().isEmpty()) {
            System.out.println("The sale has no items. Nothing was registered.");
            return;
        }
        printSaleDetail(sale);
        if (readYesNo("Confirm sale?")) {
            store.registerSale(sale);
            System.out.printf("Sale %s registered. Total: $%.2f%n", sale.getSaleId(), sale.calculateTotal());
        } else {
            System.out.println("Sale discarded.");
        }
    }

    /** Builds an id like S-0001 that is not used yet. */
    private String nextSaleId() {
        int number = store.getSales().size() + 1;
        String id = String.format("S-%04d", number);
        while (store.findSaleById(id) != null) {
            number++;
            id = String.format("S-%04d", number);
        }
        return id;
    }

    private void cancelSale() {
        String id = readLine("Sale id: ");
        Sale sale = findExistingSale(id);
        printSaleDetail(sale);
        if (readYesNo("Cancel this sale and return the units to stock?")) {
            store.cancelSale(id);
            System.out.println("Sale cancelled. It stays in the history.");
        }
    }

    private void viewSale() {
        printSaleDetail(findExistingSale(readLine("Sale id: ")));
    }

    private void searchSalesByDate() {
        LocalDate from = readDate("From date (yyyy-MM-dd): ");
        LocalDate to = readDate("To date (yyyy-MM-dd): ");
        printSales(store.findSalesByDateRange(from, to));
    }

    private void searchSalesByTitle() {
        printSales(store.findSalesByProductName(readLine("Part of the title: ")));
    }

    private void printSales(ArrayList<Sale> sales) {
        if (sales.isEmpty()) {
            System.out.println("No sales found.");
            return;
        }
        for (Sale sale : sales) {
            System.out.println(sale);
        }
        System.out.println(sales.size() + " sale(s).");
    }

    private void printSaleDetail(Sale sale) {
        System.out.println(sale);
        for (SaleItem item : sale.getItems()) {
            System.out.printf("   %s (%s) x%d @ $%.2f = $%.2f%n", item.getProduct().getName(),
                    item.getProduct().getCode(), item.getQuantity(), item.getUnitPrice(), item.getSubtotal());
        }
    }

    private Sale findExistingSale(String id) {
        Sale sale = store.findSaleById(id);
        if (sale == null) {
            throw new IllegalArgumentException("Sale not found: " + id);
        }
        return sale;
    }

    // =====================================================================
    // Listings and reports
    // =====================================================================

    private void reportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- LISTINGS AND REPORTS ---");
            System.out.println("1. Full catalog");
            System.out.println("2. Available products");
            System.out.println("3. Low stock products");
            System.out.println("4. Sales history");
            System.out.println("5. Revenue and units sold by period");
            System.out.println("6. Total revenue and inventory value");
            System.out.println("0. Back");
            switch (readInt("Choose an option: ")) {
                case 1 -> safely(this::listCatalog);
                case 2 -> safely(() -> printProducts(store.listAvailableProducts()));
                case 3 -> safely(this::listLowStock);
                case 4 -> safely(() -> printSales(store.getSales()));
                case 5 -> safely(this::periodReport);
                case 6 -> safely(this::totals);
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void listLowStock() {
        ArrayList<Product> result = new ArrayList<>();
        for (Product product : store.getProducts()) {
            if (product.isActive() && product.getStock() <= Recommender.LOW_STOCK_THRESHOLD) {
                result.add(product);
            }
        }
        System.out.println("Products with " + Recommender.LOW_STOCK_THRESHOLD + " units or less:");
        printProducts(result);
    }

    private void periodReport() {
        LocalDate from = readDate("From date (yyyy-MM-dd): ");
        LocalDate to = readDate("To date (yyyy-MM-dd): ");
        ArrayList<Sale> sales = store.findSalesByDateRange(from, to);
        Map<String, Integer> units = new LinkedHashMap<>();
        Map<String, Double> income = new LinkedHashMap<>();
        for (Sale sale : sales) {
            if (sale.isCancelled()) {
                continue;
            }
            for (SaleItem item : sale.getItems()) {
                String key = item.getProduct().getName();
                units.merge(key, item.getQuantity(), Integer::sum);
                income.merge(key, item.getSubtotal(), Double::sum);
            }
        }
        System.out.println("Report from " + from + " to " + to);
        if (units.isEmpty()) {
            System.out.println("No completed sales in this period.");
            return;
        }
        for (String title : units.keySet()) {
            System.out.printf("  %-28s units: %4d   income: $%10.2f%n", title, units.get(title), income.get(title));
        }
        System.out.printf("TOTAL units: %d   TOTAL income: $%.2f%n",
                store.calculateUnitsSold(from, to), store.calculateRevenue(from, to));
    }

    private void totals() {
        System.out.printf("Total revenue (not cancelled sales): $%.2f%n", store.calculateTotalRevenue());
        System.out.printf("Inventory value at sale prices:      $%.2f%n", store.calculateInventoryValue());
    }

    // =====================================================================
    // Recommendations
    // =====================================================================

    private void recommendationsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- RECOMMENDATIONS ---");
            System.out.println("1. Titles to restock");
            System.out.println("2. Games recommended for a customer");
            System.out.println("3. Games by genre or platform");
            System.out.println("4. Best selling games");
            System.out.println("0. Back");
            switch (readInt("Choose an option: ")) {
                case 1 -> safely(this::recommendRestock);
                case 2 -> safely(this::recommendForCustomer);
                case 3 -> safely(this::recommendByGenreOrPlatform);
                case 4 -> safely(() -> printGames(Recommender.bestSellingGames(store, 5)));
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void recommendRestock() {
        int days = readInt("Look at sales of the last N days: ");
        ArrayList<Recommender.RestockSuggestion> suggestions = Recommender.suggestRestock(store, days);
        if (suggestions.isEmpty()) {
            System.out.println("Nothing needs restocking right now.");
            return;
        }
        for (Recommender.RestockSuggestion suggestion : suggestions) {
            System.out.println(suggestion);
        }
    }

    private void recommendForCustomer() {
        Customer customer = findExistingCustomer(readLine("Customer id: "));
        String platform = Recommender.favoritePlatform(store, customer);
        String genre = Recommender.favoriteGenre(store, customer);
        if (platform == null) {
            System.out.println(customer.getFullName() + " has no game purchases yet. Showing best sellers.");
        } else {
            System.out.println(customer.getFullName() + " usually buys " + genre + " games for " + platform + ".");
        }
        printGames(Recommender.recommendForCustomer(store, customer, 5));
    }

    private void recommendByGenreOrPlatform() {
        printGames(Recommender.recommendByGenreOrPlatform(store, readLine("Genre or platform: "), 5));
    }

    private void printGames(ArrayList<VideoGame> games) {
        if (games.isEmpty()) {
            System.out.println("No games to recommend.");
            return;
        }
        for (VideoGame game : games) {
            System.out.printf("[%s] %s - %s / %s - $%.2f - Stock: %d - Units sold: %d%n",
                    game.getCode(), game.getName(), game.getPlatform(), game.getGenre(),
                    game.calculateSalePrice(), game.getStock(), Recommender.totalUnitsSold(store, game));
        }
    }

    // =====================================================================
    // Save / Load and CSV export
    // =====================================================================

    private void saveLoadMenu() {
        System.out.println();
        System.out.println("--- SAVE / LOAD ---");
        System.out.println("1. Save now");
        System.out.println("2. Load from file (replaces the current data)");
        System.out.println("0. Back");
        switch (readInt("Choose an option: ")) {
            case 1 -> {
                try {
                    FileManager.save(store, FileManager.DEFAULT_PATH);
                    System.out.println("Saved to " + FileManager.DEFAULT_PATH);
                } catch (IOException e) {
                    System.out.println("Could not save: " + e.getMessage());
                }
            }
            case 2 -> {
                if (readYesNo("Unsaved changes will be lost. Continue?")) {
                    try {
                        store = FileManager.load(FileManager.DEFAULT_PATH);
                        System.out.println("Loaded from " + FileManager.DEFAULT_PATH);
                    } catch (IOException | ClassNotFoundException e) {
                        System.out.println("Could not load: " + e.getMessage());
                    }
                }
            }
            case 0 -> { }
            default -> System.out.println("Invalid option.");
        }
    }

    private void exportMenu() {
        System.out.println();
        System.out.println("--- EXPORT CSV ---");
        System.out.println("1. Product catalog");
        System.out.println("2. Sales history");
        System.out.println("3. Sales of a date range");
        System.out.println("0. Back");
        int option = readInt("Choose an option: ");
        try {
            switch (option) {
                case 1 -> {
                    String path = readLineOrDefault("File name", "products.csv");
                    CsvExporter.exportProducts(store, path);
                    System.out.println("Exported to " + path);
                }
                case 2 -> {
                    String path = readLineOrDefault("File name", "sales.csv");
                    CsvExporter.exportSales(store.getSales(), path);
                    System.out.println("Exported to " + path);
                }
                case 3 -> {
                    LocalDate from = readDate("From date (yyyy-MM-dd): ");
                    LocalDate to = readDate("To date (yyyy-MM-dd): ");
                    ArrayList<Sale> sales = store.findSalesByDateRange(from, to);
                    String path = readLineOrDefault("File name", "sales_" + from + "_" + to + ".csv");
                    CsvExporter.exportSales(sales, path);
                    System.out.println("Exported " + sales.size() + " sale(s) to " + path);
                }
                case 0 -> { }
                default -> System.out.println("Invalid option.");
            }
        } catch (IOException e) {
            System.out.println("Could not export: " + e.getMessage());
        } catch (InputEndedException e) {
            throw e;
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // =====================================================================
    // Input helpers
    // =====================================================================

    /** Reads a trimmed line. Throws InputEndedException when there is no more input. */
    private String readLine(String prompt) {
        System.out.print(prompt);
        try {
            return scanner.nextLine().trim();
        } catch (NoSuchElementException e) {
            throw new InputEndedException();
        }
    }

    private String readLineOrDefault(String prompt, String defaultValue) {
        String value = readLine(prompt + " [" + defaultValue + "]: ");
        return value.isEmpty() ? defaultValue : value;
    }

    /** Reads an integer, asking again until the input is valid. */
    private int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    /** Reads a decimal number, asking again until the input is valid. */
    private double readDouble(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return parseDouble(text);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private double parseDouble(String text) {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            String text = readLine(prompt + " (y/n): ").toLowerCase();
            if (text.equals("y") || text.equals("yes")) {
                return true;
            }
            if (text.equals("n") || text.equals("no")) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readLine(prompt));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use the format yyyy-MM-dd.");
            }
        }
    }
}
