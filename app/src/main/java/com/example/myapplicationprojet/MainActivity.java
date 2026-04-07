package com.example.myapplicationprojet;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private GuestHouseViewModel guestHouseViewModel;
    private GuestHouseAdapter adapter;
    private TextView tvStatCount, tvStatRegions, tvStatRating, tvTitleList;
    private TextView chipAll, chipTunis, chipSahel, chipSud;

    private final ActivityResultLauncher<Intent> addActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    GuestHouse guestHouse = new GuestHouse(
                            data.getStringExtra(AddEditGuestHouseActivity.EXTRA_NAME),
                            data.getStringExtra(AddEditGuestHouseActivity.EXTRA_REGION),
                            data.getStringExtra(AddEditGuestHouseActivity.EXTRA_CITY),
                            data.getDoubleExtra(AddEditGuestHouseActivity.EXTRA_PRICE, 0.0),
                            data.getFloatExtra(AddEditGuestHouseActivity.EXTRA_RATING, 0f),
                            data.getStringExtra(AddEditGuestHouseActivity.EXTRA_PHONE),
                            data.getStringExtra(AddEditGuestHouseActivity.EXTRA_WEB),
                            data.getStringExtra(AddEditGuestHouseActivity.EXTRA_FB),
                            data.getStringExtra(AddEditGuestHouseActivity.EXTRA_INSTA),
                            data.getStringExtra(AddEditGuestHouseActivity.EXTRA_DESC),
                            data.getStringExtra(AddEditGuestHouseActivity.EXTRA_IMAGE),
                            data.getDoubleExtra(AddEditGuestHouseActivity.EXTRA_LAT, 0.0),
                            data.getDoubleExtra(AddEditGuestHouseActivity.EXTRA_LNG, 0.0)
                    );

                    int id = data.getIntExtra(AddEditGuestHouseActivity.EXTRA_ID, -1);
                    if (id == -1) {
                        guestHouseViewModel.insert(guestHouse);
                        // On réinitialise les filtres pour voir la nouvelle maison immédiatement
                        resetFilters();
                        Toast.makeText(this, "Maison ajoutée", Toast.LENGTH_SHORT).show();
                    } else {
                        guestHouse.setId(id);
                        guestHouseViewModel.update(guestHouse);
                        Toast.makeText(this, "Maison mise à jour", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();
        setupViewModel();
        setupSearch();
        setupFilterChips();
        setupBottomNav();

        findViewById(R.id.fab_add).setOnClickListener(v -> openAddActivity());
        findViewById(R.id.btn_see_all).setOnClickListener(v -> resetFilters());
        
        // S'assurer que les filtres sont à "ALL" au démarrage
        resetFilters();
    }

    private void resetFilters() {
        if (guestHouseViewModel != null) {
            guestHouseViewModel.setShowFavoritesOnly(false);
            guestHouseViewModel.setRegionFilter("ALL");
            guestHouseViewModel.setSearchQuery("");
        }
        updateTitle("Toutes les demeures");
        updateChipsUI("Tout");
        EditText searchEdit = findViewById(R.id.edit_text_search);
        if (searchEdit != null) searchEdit.setText("");
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        tvStatCount = findViewById(R.id.tv_stat_count);
        tvStatRegions = findViewById(R.id.tv_stat_regions);
        tvStatRating = findViewById(R.id.tv_stat_rating);
        tvTitleList = findViewById(R.id.tv_title_list);

        chipAll = findViewById(R.id.chip_all);
        chipTunis = findViewById(R.id.chip_tunis);
        chipSahel = findViewById(R.id.chip_sahel);
        chipSud = findViewById(R.id.chip_sud);
    }

    private void setupRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        adapter = new GuestHouseAdapter();
        recyclerView.setAdapter(adapter);

        adapter.setOnFavoriteClickListener(guestHouse -> {
            guestHouse.setFavorite(!guestHouse.isFavorite());
            guestHouseViewModel.update(guestHouse);
        });

        adapter.setOnDeleteClickListener(guestHouse -> {
            new AlertDialog.Builder(this)
                    .setTitle("Supprimer")
                    .setMessage("Voulez-vous vraiment supprimer " + guestHouse.getName() + " ?")
                    .setPositiveButton("Oui", (dialog, which) -> guestHouseViewModel.delete(guestHouse))
                    .setNegativeButton("Non", null)
                    .show();
        });

        adapter.setOnItemClickListener(guestHouse -> {
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);
            intent.putExtra("GUEST_HOUSE_NAME", guestHouse.getName());
            intent.putExtra("GUEST_HOUSE_DESC", guestHouse.getDescription());
            intent.putExtra("GUEST_HOUSE_PHONE", guestHouse.getPhone());
            intent.putExtra("GUEST_HOUSE_WEB", guestHouse.getWebsite());
            intent.putExtra("GUEST_HOUSE_FB", guestHouse.getFacebook());
            intent.putExtra("GUEST_HOUSE_INSTA", guestHouse.getInstagram());
            intent.putExtra("GUEST_HOUSE_LAT", guestHouse.getLatitude());
            intent.putExtra("GUEST_HOUSE_LNG", guestHouse.getLongitude());
            intent.putExtra("GUEST_HOUSE_IMAGE", guestHouse.getImageUrl());
            startActivity(intent);
        });
    }

    private void setupViewModel() {
        guestHouseViewModel = new ViewModelProvider(this).get(GuestHouseViewModel.class);
        guestHouseViewModel.getAllGuestHouses().observe(this, guestHouses -> {
            adapter.submitList(guestHouses);
            updateStatistics(guestHouses);
        });
    }

    private void updateStatistics(List<GuestHouse> list) {
        if (list == null || list.isEmpty()) {
            tvStatCount.setText("0");
            tvStatRegions.setText("0");
            tvStatRating.setText("0.0★");
            return;
        }

        tvStatCount.setText(String.valueOf(list.size()));

        Set<String> regions = new HashSet<>();
        float totalRating = 0;
        for (GuestHouse g : list) {
            if (g.getRegion() != null) regions.add(g.getRegion());
            totalRating += g.getRating();
        }
        tvStatRegions.setText(String.valueOf(regions.size()));
        tvStatRating.setText(String.format(Locale.getDefault(), "%.1f★", totalRating / list.size()));
    }

    private void setupSearch() {
        EditText searchEdit = findViewById(R.id.edit_text_search);
        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                guestHouseViewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilterChips() {
        chipAll.setOnClickListener(v -> {
            guestHouseViewModel.setRegionFilter("ALL");
            updateChipsUI("Tout");
            updateTitle("Toutes les demeures");
        });
        chipTunis.setOnClickListener(v -> {
            guestHouseViewModel.setRegionFilter("Tunis");
            updateChipsUI("Tunis");
            updateTitle("Demeures à Tunis");
        });
        chipSahel.setOnClickListener(v -> {
            guestHouseViewModel.setRegionFilter("Sahel");
            updateChipsUI("Sahel");
            updateTitle("Demeures au Sahel");
        });
        chipSud.setOnClickListener(v -> {
            guestHouseViewModel.setRegionFilter("Sud Ouest");
            updateChipsUI("Sud Ouest");
            updateTitle("Demeures au Sud");
        });
    }

    private void updateChipsUI(String activeRegion) {
        int activeBg = R.drawable.chip_active_bg;
        int inactiveBg = R.drawable.chip_inactive_bg;
        int white = ContextCompat.getColor(this, R.color.white);
        int gray = ContextCompat.getColor(this, R.color.charcoal_mid);

        if (chipAll != null) {
            chipAll.setBackgroundResource(activeRegion.equals("Tout") ? activeBg : inactiveBg);
            chipAll.setTextColor(activeRegion.equals("Tout") ? white : gray);
        }
        if (chipTunis != null) {
            chipTunis.setBackgroundResource(activeRegion.equals("Tunis") ? activeBg : inactiveBg);
            chipTunis.setTextColor(activeRegion.equals("Tunis") ? white : gray);
        }
        if (chipSahel != null) {
            chipSahel.setBackgroundResource(activeRegion.equals("Sahel") ? activeBg : inactiveBg);
            chipSahel.setTextColor(activeRegion.equals("Sahel") ? white : gray);
        }
        if (chipSud != null) {
            chipSud.setBackgroundResource(activeRegion.equals("Sud Ouest") ? activeBg : inactiveBg);
            chipSud.setTextColor(activeRegion.equals("Sud Ouest") ? white : gray);
        }
    }

    private void updateTitle(String title) {
        if (tvTitleList != null) tvTitleList.setText(title);
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                resetFilters();
                return true;
            } else if (itemId == R.id.nav_favorites) {
                guestHouseViewModel.setShowFavoritesOnly(true);
                updateTitle("Mes Coups de ❤️");
                return true;
            } else if (itemId == R.id.nav_add) {
                openAddActivity();
                return true;
            }
            return false;
        });
    }

    private void openAddActivity() {
        Intent intent = new Intent(MainActivity.this, AddEditGuestHouseActivity.class);
        addActivityResultLauncher.launch(intent);
    }
}
