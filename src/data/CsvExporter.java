package data;

import domain.Product;
import domain.Sale;
import domain.SaleItem;
import domain.Store;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.ArrayList;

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

    /** Writes all sales and their line items to a CSV file. */
    public static void exportSales(ArrayList<Sale> sales, String path) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println("sale_id,date,employee,customer,product_code,product_name,quantity,unit_price,subtotal,registered,cancelled");
            for (Sale sale : sales) {
                String employeeName = sale.getEmployee().getFullName();
                String customerName = sale.getCustomer() == null ? "" : sale.getCustomer().getFullName();
                for (SaleItem item : sale.getItems()) {
                    writer.println(String.join(",",
                            escape(sale.getSaleId()),
                            escape(sale.getDateTime().toLocalDate().toString()),
                            escape(employeeName),
                            escape(customerName),
                            escape(item.getProduct().getCode()),
                            escape(item.getProduct().getName()),
                            String.valueOf(item.getQuantity()),
                            String.format(Locale.US, "%.2f", item.getUnitPrice()),
                            String.format(Locale.US, "%.2f", item.getSubtotal()),
                            String.valueOf(sale.isRegistered()),
                            String.valueOf(sale.isCancelled())));
                }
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