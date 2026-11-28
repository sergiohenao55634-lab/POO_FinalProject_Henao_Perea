package data;

import domain.Product;
import domain.Store;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;

/** Exports the product catalog to a CSV file. */
public class CsvExporter {

    /** Writes all products to a CSV file with column headers. */
    public static void exportProducts(Store store, String path) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println("code,category,name,base_price,sale_price,stock,active");
            for (Product product : store.getProducts()) {
                writer.println(String.join(",",
                        escape(product.getCode()),
                        escape(product.getCategory()),
                        escape(product.getName()),
                        String.format(Locale.US, "%.2f", product.getPrice()),
                        String.format(Locale.US, "%.2f", product.calculateSalePrice()),
                        String.valueOf(product.getStock()),
                        String.valueOf(product.isActive())));
            }
        }
    }

    /** Wraps a value in quotes when it contains commas or quotes. */
    private static String escape(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}