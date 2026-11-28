import data.FileManager;
import domain.Store;
import ui.ConsoleMenu;

import java.io.File;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        Store store;
        try {
            boolean hasSavedData = new File(FileManager.DEFAULT_PATH).exists();
            store = FileManager.load(FileManager.DEFAULT_PATH);
            System.out.println(hasSavedData ? "Data loaded from " + FileManager.DEFAULT_PATH
                    : "No saved data found. Starting with an empty store.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Could not read the saved data (" + e.getMessage() + "). Starting with an empty store.");
            store = new Store("Video Game Store", "Main branch");
        }

        ConsoleMenu menu = new ConsoleMenu(store);
        try {
            menu.start();
        } finally {
            try {
                FileManager.save(menu.getStore(), FileManager.DEFAULT_PATH);
                System.out.println("Data saved to " + FileManager.DEFAULT_PATH);
            } catch (IOException e) {
                System.out.println("Could not save the data: " + e.getMessage());
            }
        }
    }
}