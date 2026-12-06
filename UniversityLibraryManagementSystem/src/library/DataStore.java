package library;

import java.io.*;

public class DataStore {
    private static final String DATA_FILE = "library-data.dat";

    public LibraryData load() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return new LibraryData();
        }

        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            Object object = input.readObject();
            if (object instanceof LibraryData) {
                return (LibraryData) object;
            }
        } catch (IOException | ClassNotFoundException exception) {
            System.out.println("Could not read saved data. Starting with an empty library.");
            System.out.println("Details: " + exception.getMessage());
        }
        return new LibraryData();
    }

    public void save(LibraryData data) {
        try (ObjectOutputStream output =
                     new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            output.writeObject(data);
        } catch (IOException exception) {
            System.out.println("WARNING: Data could not be saved: " + exception.getMessage());
        }
    }
}
