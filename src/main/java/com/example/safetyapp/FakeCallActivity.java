package com.example.safetyapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class FakeCallActivity extends AppCompatActivity {

    private Button btnFakeCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fake_call);

        btnFakeCall = findViewById(R.id.btnFakeCall);

        btnFakeCall.setOnClickListener(v -> {
            Toast.makeText(this, "Fake call will ring in 10 seconds...", Toast.LENGTH_SHORT).show();

            // Delay 10 seconds before starting incoming call screen
            new Handler().postDelayed(() -> {
                Intent intent = new Intent(FakeCallActivity.this, IncomingCallActivity.class);
                startActivity(intent);
            }, 10000); // 10000 ms = 10 seconds
        });
    }
}
