package com.example.myapplicationprojet;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

public class GuestHouseRepository {
    private GuestHouseDao mGuestHouseDao;
    private LiveData<List<GuestHouse>> mAllGuestHouses;

    public GuestHouseRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        mGuestHouseDao = db.guestHouseDao();
        mAllGuestHouses = mGuestHouseDao.getAllGuestHouses();
    }

    public LiveData<List<GuestHouse>> getAllGuestHouses() {
        return mAllGuestHouses;
    }

    public void insert(GuestHouse guestHouse) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mGuestHouseDao.insert(guestHouse);
        });
    }

    public void update(GuestHouse guestHouse) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mGuestHouseDao.update(guestHouse);
        });
    }

    public void delete(GuestHouse guestHouse) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mGuestHouseDao.delete(guestHouse);
        });
    }
    
    public LiveData<List<GuestHouse>> getGuestHousesByRegion(String region) {
        return mGuestHouseDao.getGuestHousesByRegion(region);
    }

    public LiveData<List<GuestHouse>> getFavoriteGuestHouses() {
        return mGuestHouseDao.getFavoriteGuestHouses();
    }
}
