package data;

import domain.Store;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/** Saves and loads the whole store using Java serialization. */
public class FileManager {

    public static final String DEFAULT_PATH = "store.dat";

    /** Writes the store state to a file. */
    public static void save(Store store, String path) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(path))) {
            out.writeObject(store);
        }
    }

    /** Reads the store from a file, or returns a new store if the file does not exist. */
    public static Store load(String path) throws IOException, ClassNotFoundException {
        File file = new File(path);
        if (!file.exists()) {
            return new Store("Video Game Store", "Main branch");
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (Store) in.readObject();
        }
    }
}