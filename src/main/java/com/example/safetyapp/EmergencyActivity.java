package com.example.safetyapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EmergencyActivity extends AppCompatActivity {

    private Button btnNearbyPolice, btnNearbyHospital, btnNearbyFire;
    private Button btnPoliceCall, btnAmbulanceCall, btnFireCall, btnWomenCall;
    private Button btnChildCall, btnSeniorCall, btnDisasterCall, btnRoadAccidentCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency);

        // Nearby service buttons
        btnNearbyPolice = findViewById(R.id.btnNearbyPolice);
        btnNearbyHospital = findViewById(R.id.btnNearbyHospital);
        btnNearbyFire = findViewById(R.id.btnNearbyFire);

        // Emergency helpline buttons
        btnPoliceCall = findViewById(R.id.btnPoliceCall);
        btnAmbulanceCall = findViewById(R.id.btnAmbulanceCall);
        btnFireCall = findViewById(R.id.btnFireCall);
        btnWomenCall = findViewById(R.id.btnWomenCall);
        btnChildCall = findViewById(R.id.btnChildCall);
        btnSeniorCall = findViewById(R.id.btnSeniorCall);
        btnDisasterCall = findViewById(R.id.btnDisasterCall);
        btnRoadAccidentCall = findViewById(R.id.btnRoadAccidentCall);

        // Nearby services -> Google Maps
        btnNearbyPolice.setOnClickListener(v -> openNearbyPlace("police station"));
        btnNearbyHospital.setOnClickListener(v -> openNearbyPlace("hospital"));
        btnNearbyFire.setOnClickListener(v -> openNearbyPlace("fire station"));

        // Emergency Numbers -> Dialpad
        btnPoliceCall.setOnClickListener(v -> dialNumber("100"));
        btnAmbulanceCall.setOnClickListener(v -> dialNumber("108"));
        btnFireCall.setOnClickListener(v -> dialNumber("101"));
        btnWomenCall.setOnClickListener(v -> dialNumber("1091"));
        btnChildCall.setOnClickListener(v -> dialNumber("1098"));
        btnSeniorCall.setOnClickListener(v -> dialNumber("14567"));
        btnDisasterCall.setOnClickListener(v -> dialNumber("108"));  // Some regions use same as ambulance
        btnRoadAccidentCall.setOnClickListener(v -> dialNumber("1073"));
    }

    // Open nearby place in Google Maps (with fallback)
    private void openNearbyPlace(String place) {
        String geoUri = "geo:0,0?q=" + Uri.encode(place);

        try {
            // Try opening in Google Maps app
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri));
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                throw new Exception("Google Maps not found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback to web search if Maps app not working
            String webUrl = "https://www.google.com/maps/search/" + Uri.encode(place);
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl));
            startActivity(browserIntent);
        }
    }


    // Open dialer with number pre-filled
    private void dialNumber(String number) {
        Intent dialIntent = new Intent(Intent.ACTION_DIAL);
        dialIntent.setData(Uri.parse("tel:" + number));
        startActivity(dialIntent);
    }
}