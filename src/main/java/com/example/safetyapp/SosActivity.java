package com.example.safetyapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.Toast;
import android.content.Intent;
import android.net.Uri;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;

public class SosActivity extends AppCompatActivity {

    private Button btnGetLocation, btnSendSOS;
    private DatabaseHelper dbHelper;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int PERMISSION_REQUEST_CODE = 101;
    private String currentLocationUrl = "Location not available";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sos);

        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnSendSOS = findViewById(R.id.btnSendSOS);

        btnGetLocation.setOnClickListener(v -> fetchCurrentLocation());
        btnSendSOS.setOnClickListener(v -> sendSOSToAllContacts());
    }

    // Fetch current location
    private void fetchCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    PERMISSION_REQUEST_CODE);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                double lat = location.getLatitude();
                double lng = location.getLongitude();
                currentLocationUrl = "geo:" + lat + "," + lng + "?q=" + lat + "," + lng + "(My+Location)";

                // Open Google Maps with the location
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(currentLocationUrl));
                mapIntent.setPackage("com.google.android.apps.maps");

                try {
                    startActivity(mapIntent);
                } catch (Exception e) {
                    // Google Maps not found, fallback to generic map apps
                    Intent fallbackIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(currentLocationUrl));
                    if (fallbackIntent.resolveActivity(getPackageManager()) != null) {
                        startActivity(fallbackIntent);
                    } else {
                        Toast.makeText(this, "No app available to open map", Toast.LENGTH_SHORT).show();
                    }
                }


            } else {
                Toast.makeText(this, "Unable to fetch location", Toast.LENGTH_SHORT).show();
            }
        });
    }


    // Send SOS message to all emergency contacts
    private void sendSOSToAllContacts() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    PERMISSION_REQUEST_CODE);
            return;
        }

        ArrayList<String> numbers = dbHelper.getAllNumbers();
        if (numbers.isEmpty()) {
            Toast.makeText(this, "No emergency contacts found!", Toast.LENGTH_SHORT).show();
            return;
        }

        String message = "I am in emergency! Please help me. My location: " + currentLocationUrl;

        for (String number : numbers) {
            sendSOSMessage(number, message);
        }

        Toast.makeText(this, "SOS sent to all contacts!", Toast.LENGTH_SHORT).show();
    }

    // SMS sending method
    private void sendSOSMessage(String number, String message) {
        // First get the last known location
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();

                        // Add Google Maps link to the message
                        String locationUrl = "http://maps.google.com/?q=" + latitude + "," + longitude;
                        String finalMessage = message + "\nMy Location: " + locationUrl;

                        try {
                            SmsManager smsManager = SmsManager.getDefault();
                            smsManager.sendTextMessage(number, null, finalMessage, null, null);
                            Toast.makeText(SosActivity.this, "SOS Message Sent with Location!", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            Toast.makeText(SosActivity.this, "Failed to send SMS", Toast.LENGTH_SHORT).show();
                            e.printStackTrace();
                        }
                    } else {
                        Toast.makeText(SosActivity.this, "Unable to fetch location", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    // Handle permission results
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                Toast.makeText(this, "Permissions granted! Click button again.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permissions denied! Cannot perform action.", Toast.LENGTH_SHORT).show();
            }
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }
}
