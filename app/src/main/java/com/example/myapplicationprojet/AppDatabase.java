package com.example.myapplicationprojet;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {GuestHouse.class}, version = 4, exportSchema = false)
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
                
                // On utilise un thread séparé pour vérifier et insérer les données
                databaseWriteExecutor.execute(() -> {
                    // On vide la table pour forcer la regénération des nouvelles données à chaque ouverture durant le développement
                    dao.deleteAll();

                    // --- RÉGION : TUNIS ---
                    dao.insert(new GuestHouse("Dar El Jeld", "Tunis", "Médina", 480.0, 4.9f,
                            "+216 71 560 916", "dareljeld.com", "facebook.com/dareljeld",
                            "instagram.com/dareljeld", "Une demeure historique transformée en hôtel de luxe au cœur de la Médina de Tunis.",
                            "darjbal", 36.7992, 10.1706));

                    dao.insert(new GuestHouse("Dar Said", "Tunis", "Sidi Bou Saïd", 420.0, 4.7f,
                            "+216 71 729 666", "darsaid.com.tn", "facebook.com/darsaid",
                            "instagram.com/darsaid", "Hôtel de charme offrant une vue imprenable sur le golfe de Tunis.",
                            "darjbal", 36.8712, 10.3456));

                    dao.insert(new GuestHouse("La Villa Bleue", "Tunis", "Sidi Bou Saïd", 550.0, 4.9f,
                            "+216 71 742 000", "lavillableue.com", "facebook.com/lavillableue",
                            "instagram.com/lavillableue", "Une perle architecturale surplombant la mer Méditerranée.",
                            "darjbal", 36.8715, 10.3460));

                    // --- RÉGION : CAP BON ---
                    dao.insert(new GuestHouse("Dar Sabri", "Cap Bon", "Nabeul", 350.0, 4.6f,
                            "+216 25 363 363", "darsabri.com", "facebook.com/darsabri",
                            "instagram.com/darsabri", "Un riad contemporain alliant luxe et tradition au coeur de Nabeul.",
                            "dardhief", 36.4561, 10.7376));

                    dao.insert(new GuestHouse("Dar El Gaïed", "Cap Bon", "Nabeul", 390.0, 4.8f,
                            "+216 58 454 000", "darelgaied.com", "facebook.com/darelgaied",
                            "instagram.com/darelgaied", "Demeure d'exception nichée dans un jardin luxuriant.",
                            "dardhief", 36.4522, 10.7333));

                    // --- RÉGION : SAHEL ---
                    dao.insert(new GuestHouse("Dar Antonia", "Sahel", "Sousse", 320.0, 4.5f,
                            "+216 53 531 343", "darantonia.com", "facebook.com/darantonia",
                            "instagram.com/darantonia", "Maison d'hôtes de design située dans la médina de Sousse.",
                            "hi", 35.8275, 10.6372));

                    // --- RÉGION : SUD OUEST ---
                    dao.insert(new GuestHouse("Dar Hi", "Sud Ouest", "Nefta", 410.0, 4.8f,
                            "+216 76 432 779", "dar-hi.net", "facebook.com/DarHiNefta",
                            "instagram.com/darhi_nefta", "Concept écologique et design face à la corbeille de Nefta.",
                            "hi", 33.8731, 7.8778));

                    dao.insert(new GuestHouse("Dar Dhiafa", "Djerba", "Erriadh", 250.0, 4.3f,
                            "+216 75 671 166", "dardhiafa.tn", "facebook.com/dardhiafa",
                            "instagram.com/dardhiafa", "Une immersion authentique dans l'architecture traditionnelle djerbienne.",
                            "dardhief", 33.8167, 10.8500));

                    dao.insert(new GuestHouse("Dar Bibine", "Djerba", "Erriadh", 280.0, 4.6f,
                            "+216 22 232 425", "darbibine.com", "facebook.com/darbibine",
                            "instagram.com/darbibine", "Maison d'hôtes alliant style épuré et artisanat local à Djerba Hood.",
                            "dardhief", 33.8175, 10.8490));

                    // --- RÉGION : NORD ---
                    dao.insert(new GuestHouse("Dar Chennoufi", "Nord", "Le Kef", 180.0, 4.2f,
                            "+216 23 125 125", "darchennoufi.com", "facebook.com/darchennoufi",
                            "instagram.com/darchennoufi", "Maison d'hôtes au milieu des oliviers dans la campagne du Kef.",
                            "darjbal", 36.1822, 8.7147));
                    
                    dao.insert(new GuestHouse("Dar Zaghouan", "Nord", "Zaghouan", 210.0, 4.4f,
                            "+216 72 675 222", "darzaghouan.com", "facebook.com/darzaghouane",
                            "instagram.com/darzaghouan", "Gîte rural écologique au pied de la montagne de Zaghouan.",
                            "darjbal", 36.4022, 10.1420));
                });
            });
        }
    };
}
