package com.example.myapplicationprojet;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface GuestHouseDao {
    @Insert
    void insert(GuestHouse guestHouse);

    @Update
    void update(GuestHouse guestHouse);

    @Delete
    void delete(GuestHouse guestHouse);

    @Query("DELETE FROM guest_houses")
    void deleteAll();

    @Query("SELECT * FROM guest_houses ORDER BY rating DESC")
    LiveData<List<GuestHouse>> getAllGuestHouses();

    @Query("SELECT * FROM guest_houses WHERE region = :region")
    LiveData<List<GuestHouse>> getGuestHousesByRegion(String region);

    @Query("SELECT * FROM guest_houses WHERE city = :city")
    LiveData<List<GuestHouse>> getGuestHousesByCity(String city);

    @Query("SELECT * FROM guest_houses WHERE price <= :maxPrice")
    LiveData<List<GuestHouse>> getGuestHousesByPrice(double maxPrice);

    @Query("SELECT * FROM guest_houses WHERE isFavorite = 1")
    LiveData<List<GuestHouse>> getFavoriteGuestHouses();

    @Query("SELECT COUNT(*) FROM guest_houses")
    int getCount();
}
