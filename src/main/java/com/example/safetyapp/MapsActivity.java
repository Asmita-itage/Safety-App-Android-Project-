package com.example.safetyapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MapsActivity extends AppCompatActivity {

    private Button btnNearbyPolice, btnNearbyHospital;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency);

        btnNearbyPolice = findViewById(R.id.btnNearbyPolice);
        btnNearbyHospital = findViewById(R.id.btnNearbyHospital);

        btnNearbyPolice.setOnClickListener(v -> openNearbyPlace("police station"));
        btnNearbyHospital.setOnClickListener(v -> openNearbyPlace("hospital"));
    }

    private void openNearbyPlace(String place) {
        // Create geo URI with query for nearby place
        String geoUri = "geo:0,0?q=" + Uri.encode(place);

        try {
            // Try opening in Google Maps app first
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri));
            mapIntent.setPackage("com.google.android.apps.maps");

            startActivity(mapIntent);
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback: try any other app that can handle the intent
            Intent fallbackIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri));
            if (fallbackIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(fallbackIntent);
            } else {
                Toast.makeText(this, "No app available to open map", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
