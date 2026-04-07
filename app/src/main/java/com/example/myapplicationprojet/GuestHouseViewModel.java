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
    private final MutableLiveData<String> mSearchQuery = new MutableLiveData<>("");
    private final MediatorLiveData<List<GuestHouse>> mFilteredGuestHouses = new MediatorLiveData<>();

    public GuestHouseViewModel(@NonNull Application application) {
        super(application);
        mRepository = new GuestHouseRepository(application);
        LiveData<List<GuestHouse>> allHouses = mRepository.getAllGuestHouses();

        // On observe toutes les sources de changement
        mFilteredGuestHouses.addSource(allHouses, list -> performFiltering(list, mRegionFilter.getValue(), mShowFavoritesOnly.getValue(), mSortByPrice.getValue(), mSearchQuery.getValue()));
        mFilteredGuestHouses.addSource(mRegionFilter, region -> performFiltering(allHouses.getValue(), region, mShowFavoritesOnly.getValue(), mSortByPrice.getValue(), mSearchQuery.getValue()));
        mFilteredGuestHouses.addSource(mShowFavoritesOnly, fav -> performFiltering(allHouses.getValue(), mRegionFilter.getValue(), fav, mSortByPrice.getValue(), mSearchQuery.getValue()));
        mFilteredGuestHouses.addSource(mSortByPrice, sort -> performFiltering(allHouses.getValue(), mRegionFilter.getValue(), mShowFavoritesOnly.getValue(), sort, mSearchQuery.getValue()));
        mFilteredGuestHouses.addSource(mSearchQuery, query -> performFiltering(allHouses.getValue(), mRegionFilter.getValue(), mShowFavoritesOnly.getValue(), mSortByPrice.getValue(), query));
    }

    private void performFiltering(List<GuestHouse> allList, String region, Boolean showFavs, Boolean sortByPrice, String query) {
        if (allList == null) return;
        List<GuestHouse> filteredList = new ArrayList<>();
        String q = (query != null) ? query.toLowerCase().trim() : "";

        for (GuestHouse house : allList) {
            boolean matchRegion = "ALL".equals(region) || (house.getRegion() != null && house.getRegion().equalsIgnoreCase(region));
            boolean matchFav = (showFavs == null || !showFavs) || house.isFavorite();
            boolean matchSearch = q.isEmpty() || (house.getName() != null && house.getName().toLowerCase().contains(q)) || (house.getCity() != null && house.getCity().toLowerCase().contains(q));

            if (matchRegion && matchFav && matchSearch) {
                filteredList.add(house);
            }
        }
        if (sortByPrice != null && sortByPrice) {
            Collections.sort(filteredList, (o1, o2) -> Double.compare(o1.getPrice(), o2.getPrice()));
        }
        mFilteredGuestHouses.setValue(filteredList);
    }

    public LiveData<List<GuestHouse>> getAllGuestHouses() { return mFilteredGuestHouses; }
    public void setRegionFilter(String region) { mRegionFilter.setValue(region); }
    public void setSearchQuery(String query) { mSearchQuery.setValue(query); }
    public void setShowFavoritesOnly(boolean show) { mShowFavoritesOnly.setValue(show); }
    public void toggleSortByPrice() { mSortByPrice.setValue(!(mSortByPrice.getValue() != null && mSortByPrice.getValue())); }
    public void insert(GuestHouse guestHouse) { mRepository.insert(guestHouse); }
    public void update(GuestHouse guestHouse) { mRepository.update(guestHouse); }
    public void delete(GuestHouse guestHouse) { mRepository.delete(guestHouse); }
}