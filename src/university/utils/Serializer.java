package university.utils;

import java.io.*;
import java.nio.file.*;

public class Serializer {

    private Serializer() {}

    public static void save(Serializable obj, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(obj);
            System.out.println("[Serializer] Saved to " + filename);
        } catch (IOException e) {
            System.err.println("[Serializer] Error saving " + filename + ": " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T load(String filename) {
        Path path = Paths.get(filename);
        if (!Files.exists(path)) {
            System.out.println("[Serializer] File not found: " + filename);
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            T obj = (T) ois.readObject();
            System.out.println("[Serializer] Loaded from " + filename);
            return obj;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[Serializer] Error loading " + filename + ": " + e.getMessage());
            return null;
        }
    }

    public static boolean exists(String filename) {
        return Files.exists(Paths.get(filename));
    }

    public static void delete(String filename) {
        try {
            Files.deleteIfExists(Paths.get(filename));
            System.out.println("[Serializer] Deleted " + filename);
        } catch (IOException e) {
            System.err.println("[Serializer] Error deleting " + filename + ": " + e.getMessage());
        }
    }
}