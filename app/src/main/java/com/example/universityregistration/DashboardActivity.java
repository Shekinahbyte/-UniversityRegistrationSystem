package com.example.universityregistration;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {
    Button btnRegistration, btnLibrary, btnHostel, btnPayment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Connect buttons to XML
        btnRegistration = findViewById(R.id.btnRegistration);
        btnLibrary = findViewById(R.id.btnLibrary);
        btnHostel = findViewById(R.id.btnHostel);
        btnPayment = findViewById(R.id.btnPayment);

        // Open Registraton screen
        btnRegistration.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, MainActivity.class));
        });

        // Open Library screen
        btnLibrary.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, LibraryActivity.class));
        });

        // Open Hostel screen
        btnHostel.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, HostelActivity.class));
        });

        // Open Payment screen
        btnPayment.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, PaymentActivity.class));
        });

    }

}
