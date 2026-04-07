package com.example.myapplicationprojet;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {GuestHouse.class}, version = 10, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract GuestHouseDao guestHouseDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "guest_house_database")
                            .addCallback(sRoomDatabaseCallback)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            databaseWriteExecutor.execute(() -> {
                GuestHouseDao dao = INSTANCE.guestHouseDao();
                if (dao.getCount() == 0) {
                    insertDemoData(dao);
                }
            });
        }
    };

    private static void insertDemoData(GuestHouseDao dao) {
        dao.insert(new GuestHouse("Dar El Jeld", "Tunis", "Médina", 480.0, 4.9f,
                "+216 71 560 916", "dareljeld.com", "facebook.com/dareljeld",
                "instagram.com/dareljeld", "Une demeure historique transformée en hôtel de luxe.",
                "darjbal", 36.7992, 10.1706));

        dao.insert(new GuestHouse("Dar Antonia", "Sahel", "Sousse", 320.0, 4.5f,
                "+216 53 531 343", "darantonia.com", "facebook.com/darantonia",
                "instagram.com/darantonia", "Maison d'hôtes de design située dans la médina de Sousse.",
                "hi", 35.8275, 10.6372));

        dao.insert(new GuestHouse("Dar Hi", "Sud Ouest", "Nefta", 410.0, 4.8f,
                "+216 76 432 779", "dar-hi.net", "facebook.com/DarHiNefta",
                "instagram.com/darhi_nefta", "Concept écologique face à la corbeille de Nefta.",
                "hi", 33.8731, 7.8778));
        
        dao.insert(new GuestHouse("Dar Dhiafa", "Sud Ouest", "Djerba", 250.0, 4.3f,
                "+216 75 671 166", "dardhiafa.tn", "facebook.com/dardhiafa",
                "instagram.com/dardhiafa", "Architecture traditionnelle djerbienne.",
                "dardhief", 33.8167, 10.8500));
    }
}