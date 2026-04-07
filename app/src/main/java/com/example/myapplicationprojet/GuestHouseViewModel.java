package com.example.myapplicationprojet;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GuestHouseViewModel extends AndroidViewModel {
    private GuestHouseRepository mRepository;
    
    private final MutableLiveData<String> mRegionFilter = new MutableLiveData<>("ALL");
    private final MutableLiveData<Boolean> mSortByPrice = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> mShowFavoritesOnly = new MutableLiveData<>(false);
    
    private final MediatorLiveData<List<GuestHouse>> mFilteredGuestHouses = new MediatorLiveData<>();

    public GuestHouseViewModel(@NonNull Application application) {
        super(application);
        mRepository = new GuestHouseRepository(application);

        // Sources de données de base du repository
        LiveData<List<GuestHouse>> allHouses = mRepository.getAllGuestHouses();
        
        // On observe tous les changements (données, filtres, tris)
        mFilteredGuestHouses.addSource(allHouses, list -> updateFilter());
        mFilteredGuestHouses.addSource(mRegionFilter, region -> updateFilter());
        mFilteredGuestHouses.addSource(mSortByPrice, sort -> updateFilter());
        mFilteredGuestHouses.addSource(mShowFavoritesOnly, favOnly -> updateFilter());
    }

    private void updateFilter() {
        List<GuestHouse> allList = mRepository.getAllGuestHouses().getValue();
        if (allList == null) return;

        List<GuestHouse> filteredList = new ArrayList<>();
        String region = mRegionFilter.getValue();
        boolean showFavs = mShowFavoritesOnly.getValue() != null && mShowFavoritesOnly.getValue();
        boolean sortByPrice = mSortByPrice.getValue() != null && mSortByPrice.getValue();

        for (GuestHouse house : allList) {
            boolean matchRegion = "ALL".equals(region) || (house.getRegion() != null && house.getRegion().equals(region));
            boolean matchFav = !showFavs || house.isFavorite();

            if (matchRegion && matchFav) {
                filteredList.add(house);
            }
        }

        if (sortByPrice) {
            Collections.sort(filteredList, (o1, o2) -> Double.compare(o1.getPrice(), o2.getPrice()));
        }

        mFilteredGuestHouses.setValue(filteredList);
    }

    public LiveData<List<GuestHouse>> getAllGuestHouses() {
        return mFilteredGuestHouses;
    }

    public void setRegionFilter(String region) {
        mRegionFilter.setValue(region);
    }

    public void setShowFavoritesOnly(boolean show) {
        mShowFavoritesOnly.setValue(show);
    }

    public void toggleSortByPrice() {
        Boolean current = mSortByPrice.getValue();
        mSortByPrice.setValue(current != null && !current);
    }

    public void insert(GuestHouse guestHouse) {
        mRepository.insert(guestHouse);
    }

    public void update(GuestHouse guestHouse) {
        mRepository.update(guestHouse);
    }

    public void delete(GuestHouse guestHouse) {
        mRepository.delete(guestHouse);
    }
}
