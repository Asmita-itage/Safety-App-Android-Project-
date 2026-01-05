package com.example.safetyapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnSOS, btnShake, btnFakeCall, btnSafeZones, btnNearby, btnAlarm, btnContacts;
    TextView tvGuide; // for "Guide?" text on top-right

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize buttons
        btnSOS = findViewById(R.id.btnSOS);
        btnShake = findViewById(R.id.btnShake);
        btnFakeCall = findViewById(R.id.btnFakeCall);
        btnSafeZones = findViewById(R.id.btnSafeZones);
        btnNearby = findViewById(R.id.btnNearby);
        btnAlarm = findViewById(R.id.btnAlarm);
        btnContacts = findViewById(R.id.btnContacts);
        // Initialize Guide text
        tvGuide = findViewById(R.id.tvGuide);

        // Button actions
        btnSOS.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SosActivity.class)));
        btnShake.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ShakeActivity.class)));
        btnFakeCall.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, FakeCallActivity.class)));
        btnSafeZones.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SafeZonesActivity.class)));
        btnNearby.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, EmergencyActivity.class))); // ✅ FIXED
        btnAlarm.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AlarmActivity.class)));
        btnContacts.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ContactsActivity.class)));

        // Guide text click action
        tvGuide.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, GuideActivity.class)));
    }
}
