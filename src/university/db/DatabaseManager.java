package university.db;

import university.patterns.singleton.Database;
import university.patterns.singleton.Logger;
import university.utils.Serializer;

public class DatabaseManager {

    private static final String DB_FILE = "university_data.ser";
    private static final String LOG_FILE = "university_logs.ser";

    private static DatabaseManager instance;

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public void saveAll() {
        Serializer.save(Database.getInstance(), DB_FILE);
        Serializer.save(Logger.getInstance(), LOG_FILE);
        System.out.println("[DB] State saved.");
    }

    public void loadAll() {
        Database db = Serializer.load(DB_FILE);
        if (db != null) {
            Database.setInstance(db);
            System.out.println("[DB] Database loaded.");
        } else {
            System.out.println("[DB] No saved database – starting fresh.");
        }

        Logger log = Serializer.load(LOG_FILE);
        if (log != null) {
            Logger.setInstance(log);
            System.out.println("[DB] Logger loaded.");
        }
    }

    public void resetAll() {
        Serializer.delete(DB_FILE);
        Serializer.delete(LOG_FILE);
        System.out.println("[DB] Data reset.");
    }

    public boolean hasSavedData() {
        return Serializer.exists(DB_FILE);
    }
}