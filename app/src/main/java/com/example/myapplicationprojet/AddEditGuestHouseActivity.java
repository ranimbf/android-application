package com.example.myapplicationprojet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class AddEditGuestHouseActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "com.example.myapplicationprojet.EXTRA_ID";
    public static final String EXTRA_NAME = "com.example.myapplicationprojet.EXTRA_NAME";
    public static final String EXTRA_REGION = "com.example.myapplicationprojet.EXTRA_REGION";
    public static final String EXTRA_CITY = "com.example.myapplicationprojet.EXTRA_CITY";
    public static final String EXTRA_PRICE = "com.example.myapplicationprojet.EXTRA_PRICE";
    public static final String EXTRA_RATING = "com.example.myapplicationprojet.EXTRA_RATING";
    public static final String EXTRA_PHONE = "com.example.myapplicationprojet.EXTRA_PHONE";
    public static final String EXTRA_WEB = "com.example.myapplicationprojet.EXTRA_WEB";
    public static final String EXTRA_FB = "com.example.myapplicationprojet.EXTRA_FB";
    public static final String EXTRA_INSTA = "com.example.myapplicationprojet.EXTRA_INSTA";
    public static final String EXTRA_LAT = "com.example.myapplicationprojet.EXTRA_LAT";
    public static final String EXTRA_LNG = "com.example.myapplicationprojet.EXTRA_LNG";
    public static final String EXTRA_DESC = "com.example.myapplicationprojet.EXTRA_DESC";
    public static final String EXTRA_IMAGE = "com.example.myapplicationprojet.EXTRA_IMAGE";

    private EditText editTextName, editTextRegion, editTextCity, editTextPrice, editTextPhone, editTextWeb, 
            editTextFb, editTextInsta, editTextLat, editTextLng, editTextDesc;
    private RatingBar ratingBar;
    private ImageView imageViewPreview;
    private String selectedImageName = "darjbal"; // Image par défaut

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_guest_house);

        Toolbar toolbar = findViewById(R.id.add_toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        editTextName = findViewById(R.id.edit_text_name);
        editTextRegion = findViewById(R.id.edit_text_region);
        editTextCity = findViewById(R.id.edit_text_city);
        editTextPrice = findViewById(R.id.edit_text_price);
        editTextPhone = findViewById(R.id.edit_text_phone);
        editTextWeb = findViewById(R.id.edit_text_website);
        editTextFb = findViewById(R.id.edit_text_facebook);
        editTextInsta = findViewById(R.id.edit_text_instagram);
        editTextLat = findViewById(R.id.edit_text_latitude);
        editTextLng = findViewById(R.id.edit_text_longitude);
        editTextDesc = findViewById(R.id.edit_text_description);
        ratingBar = findViewById(R.id.rating_bar_input);
        imageViewPreview = findViewById(R.id.image_view_preview);

        // Sélection d'image parmi les drawables
        findViewById(R.id.button_select_image).setOnClickListener(v -> {
            String[] items = {"Dar Jbal", "Hi", "Dar Dhief"};
            String[] drawables = {"darjbal", "hi", "dardhief"};
            
            new AlertDialog.Builder(this)
                    .setTitle("Choisir une image")
                    .setItems(items, (dialog, which) -> {
                        selectedImageName = drawables[which];
                        int resId = getResources().getIdentifier(selectedImageName, "drawable", getPackageName());
                        imageViewPreview.setImageResource(resId);
                    })
                    .show();
        });

        // Action du bouton enregistrer
        findViewById(R.id.button_save).setOnClickListener(v -> saveGuestHouse());

        Intent intent = getIntent();
        if (intent.hasExtra(EXTRA_ID)) {
            setTitle("Modifier la maison");
            editTextName.setText(intent.getStringExtra(EXTRA_NAME));
            editTextRegion.setText(intent.getStringExtra(EXTRA_REGION));
            editTextCity.setText(intent.getStringExtra(EXTRA_CITY));
            editTextPrice.setText(String.valueOf(intent.getDoubleExtra(EXTRA_PRICE, 0.0)));
            ratingBar.setRating(intent.getFloatExtra(EXTRA_RATING, 0f));
            editTextPhone.setText(intent.getStringExtra(EXTRA_PHONE));
            editTextWeb.setText(intent.getStringExtra(EXTRA_WEB));
            editTextFb.setText(intent.getStringExtra(EXTRA_FB));
            editTextInsta.setText(intent.getStringExtra(EXTRA_INSTA));
            editTextLat.setText(String.valueOf(intent.getDoubleExtra(EXTRA_LAT, 0.0)));
            editTextLng.setText(String.valueOf(intent.getDoubleExtra(EXTRA_LNG, 0.0)));
            editTextDesc.setText(intent.getStringExtra(EXTRA_DESC));
            
            selectedImageName = intent.getStringExtra(EXTRA_IMAGE);
            if (selectedImageName != null && !selectedImageName.isEmpty()) {
                int resId = getResources().getIdentifier(selectedImageName, "drawable", getPackageName());
                if (resId != 0) imageViewPreview.setImageResource(resId);
            }
        } else {
            setTitle("Ajouter une maison");
        }
    }

    private void saveGuestHouse() {
        String name = editTextName.getText().toString().trim();
        String priceStr = editTextPrice.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir le nom et le prix", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent data = new Intent();
        data.putExtra(EXTRA_NAME, name);
        data.putExtra(EXTRA_REGION, editTextRegion.getText().toString());
        data.putExtra(EXTRA_CITY, editTextCity.getText().toString());
        
        try {
            data.putExtra(EXTRA_PRICE, Double.parseDouble(priceStr));
        } catch (NumberFormatException e) {
            data.putExtra(EXTRA_PRICE, 0.0);
        }
        
        data.putExtra(EXTRA_RATING, ratingBar.getRating());
        data.putExtra(EXTRA_PHONE, editTextPhone.getText().toString());
        data.putExtra(EXTRA_WEB, editTextWeb.getText().toString());
        data.putExtra(EXTRA_FB, editTextFb.getText().toString());
        data.putExtra(EXTRA_INSTA, editTextInsta.getText().toString());
        
        double lat = 0, lng = 0;
        try {
            lat = Double.parseDouble(editTextLat.getText().toString());
            lng = Double.parseDouble(editTextLng.getText().toString());
        } catch (Exception ignored) {}
        
        data.putExtra(EXTRA_LAT, lat);
        data.putExtra(EXTRA_LNG, lng);
        data.putExtra(EXTRA_DESC, editTextDesc.getText().toString());
        data.putExtra(EXTRA_IMAGE, selectedImageName);

        int id = getIntent().getIntExtra(EXTRA_ID, -1);
        if (id != -1) {
            data.putExtra(EXTRA_ID, id);
        }

        setResult(RESULT_OK, data);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
