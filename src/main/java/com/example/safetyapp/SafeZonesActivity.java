package com.example.safetyapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

public class SafeZonesActivity extends AppCompatActivity {

    FusedLocationProviderClient fusedLocationClient;
    LocationCallback locationCallback;

    // Example safe zone (latitude & longitude)
    private final double SAFE_LAT = 19.0176; // Example: Home latitude
    private final double SAFE_LNG = 72.8562; // Example: Home longitude
    private final float SAFE_RADIUS_METERS = 500; // 500 meters radius

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_safe_zones);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            return;
        }

        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setInterval(5000); // 5 sec
        locationRequest.setFastestInterval(3000);
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                for (Location location : locationResult.getLocations()) {
                    float[] distance = new float[1];
                    Location.distanceBetween(location.getLatitude(), location.getLongitude(),
                            SAFE_LAT, SAFE_LNG, distance);

                    if (distance[0] > SAFE_RADIUS_METERS) {
                        Toast.makeText(SafeZonesActivity.this,
                                "⚠ You are leaving the safe zone!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(SafeZonesActivity.this,
                                "✅ You are inside the safe zone", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        };

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        fusedLocationClient.removeLocationUpdates(locationCallback);
    }
}
