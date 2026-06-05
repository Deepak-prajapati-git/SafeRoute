package com.example.saferoute.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.saferoute.R;
import com.example.saferoute.database.DatabaseHelper;
import com.example.saferoute.models.Hazard;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.textfield.TextInputEditText;

public class ReportHazardActivity extends AppCompatActivity {

    private Spinner spinnerType;
    private TextInputEditText etDesc;
    private DatabaseHelper dbHelper;
    private FusedLocationProviderClient fusedLocationClient;
    private double currentLat = 0, currentLng = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_hazard);

        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        spinnerType = findViewById(R.id.spinner_hazard_type);
        etDesc = findViewById(R.id.et_description);
        Button btnSubmit = findViewById(R.id.btn_submit);

        String[] hazardTypes = {"Broken Streetlight", "Suspicious Activity", "Harassment Area", "Isolated Area", "Road Block", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, hazardTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        getCurrentLocation();

        btnSubmit.setOnClickListener(v -> submitReport());
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    currentLat = location.getLatitude();
                    currentLng = location.getLongitude();
                }
            });
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1001);
        }
    }

    private void submitReport() {
        String type = spinnerType.getSelectedItem().toString();
        String desc = etDesc.getText().toString().trim();

        if (currentLat == 0 && currentLng == 0) {
            Toast.makeText(this, "Location not captured yet. Please wait.", Toast.LENGTH_SHORT).show();
            return;
        }

        Hazard hazard = new Hazard(type, desc, currentLat, currentLng, "", System.currentTimeMillis());
        long id = dbHelper.addHazard(hazard);

        if (id > 0) {
            Toast.makeText(this, "Report submitted successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to submit report", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1001 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        }
    }
}
