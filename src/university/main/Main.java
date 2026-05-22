package university.main;

import university.db.DatabaseManager;
import university.db.DataSeeder;
import university.ui.MainMenu;

public class Main {

    public static void main(String[] args) {
        DatabaseManager dbMgr = DatabaseManager.getInstance();

        dbMgr.loadAll();

        if (!university.patterns.singleton.Database.getInstance().getUsers().isEmpty()) {
            System.out.println("[Main] Loaded existing data.");
        } else {
            System.out.println("[Main] No saved data found – seeding demo data.");
            DataSeeder.seed();
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n[Main] Saving state before exit...");
            dbMgr.saveAll();
        }));

        new MainMenu().show();
    }
}