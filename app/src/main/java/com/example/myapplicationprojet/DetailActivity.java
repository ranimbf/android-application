package com.example.myapplicationprojet;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Toolbar toolbar = findViewById(R.id.detail_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        Intent intent = getIntent();
        String name = intent.getStringExtra("GUEST_HOUSE_NAME");
        String desc = intent.getStringExtra("GUEST_HOUSE_DESC");
        String phone = intent.getStringExtra("GUEST_HOUSE_PHONE");
        String web = intent.getStringExtra("GUEST_HOUSE_WEB");
        String fb = intent.getStringExtra("GUEST_HOUSE_FB");
        String insta = intent.getStringExtra("GUEST_HOUSE_INSTA");
        String imageUrl = intent.getStringExtra("GUEST_HOUSE_IMAGE");
        double lat = intent.getDoubleExtra("GUEST_HOUSE_LAT", 0.0);
        double lng = intent.getDoubleExtra("GUEST_HOUSE_LNG", 0.0);

        setTitle(name);
        TextView tvDesc = findViewById(R.id.detail_description);
        tvDesc.setText(desc);

        ImageView imageView = findViewById(R.id.detail_image);
        if (imageUrl != null && !imageUrl.isEmpty()) {
            if (imageUrl.startsWith("content://") || imageUrl.startsWith("file://")) {
                imageView.setImageURI(Uri.parse(imageUrl));
            } else {
                int resId = getResources().getIdentifier(imageUrl, "drawable", getPackageName());
                if (resId != 0) {
                    imageView.setImageResource(resId);
                }
            }
        }

        Button btnPhone = findViewById(R.id.btn_phone);
        if (phone == null || phone.isEmpty()) btnPhone.setVisibility(View.GONE);
        else btnPhone.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + phone));
            startActivity(callIntent);
        });

        Button btnWeb = findViewById(R.id.btn_web);
        if (web == null || web.isEmpty()) btnWeb.setVisibility(View.GONE);
        else btnWeb.setOnClickListener(v -> openUrl(web));

        Button btnFb = findViewById(R.id.btn_facebook);
        if (fb == null || fb.isEmpty()) btnFb.setVisibility(View.GONE);
        else btnFb.setOnClickListener(v -> openUrl(fb));

        Button btnInsta = findViewById(R.id.btn_instagram);
        if (insta == null || insta.isEmpty()) btnInsta.setVisibility(View.GONE);
        else btnInsta.setOnClickListener(v -> openUrl(insta));

        Button btnItinerary = findViewById(R.id.btn_itinerary);
        if (lat == 0 && lng == 0) btnItinerary.setVisibility(View.GONE);
        else btnItinerary.setOnClickListener(v -> {
            String uri = String.format(Locale.ENGLISH, "http://maps.google.com/maps?q=%f,%f(%s)", lat, lng, name);
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));

            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                Toast.makeText(this, "Aucune application de navigation installée", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openUrl(String url) {
        if (url != null && !url.isEmpty()) {
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
            }
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setData(Uri.parse(url));
            startActivity(i);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
