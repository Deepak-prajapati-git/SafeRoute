package com.example.saferoute.activities;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.saferoute.R;
import com.example.saferoute.adapters.HazardAdapter;
import com.example.saferoute.database.DatabaseHelper;
import com.example.saferoute.models.Hazard;
import com.example.saferoute.viewmodels.HazardViewModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import androidx.lifecycle.ViewModelProvider;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private HazardViewModel hazardViewModel;
    private RecyclerView rvRecent;
    private FusedLocationProviderClient fusedLocationClient;
    private TextView tvLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        hazardViewModel = new ViewModelProvider(this).get(HazardViewModel.class);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        TextView tvGreeting = findViewById(R.id.tv_greeting);
        String userName = getSharedPreferences("SafeRoute", MODE_PRIVATE).getString("user_name", "User");
        tvGreeting.setText("Hello, " + userName + "!");

        tvLocation = findViewById(R.id.tv_location);
        
        if (androidx.core.app.ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            androidx.core.app.ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, 100);
        } else {
            updateCurrentLocation();
        }

        rvRecent = findViewById(R.id.rv_recent_reports);
        rvRecent.setLayoutManager(new LinearLayoutManager(this));

        CardView cardNavigate = findViewById(R.id.card_navigate);
        CardView cardReport = findViewById(R.id.card_report);
        CardView cardAnalytics = findViewById(R.id.card_analytics);
        CardView cardSavedRoutes = findViewById(R.id.card_saved_routes);

        cardNavigate.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, MapActivity.class));
        });

        cardReport.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ReportHazardActivity.class));
        });

        cardAnalytics.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AnalyticsActivity.class));
        });

        cardSavedRoutes.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SavedRoutesActivity.class));
        });

        findViewById(R.id.btn_profile).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        });

        hazardViewModel.getHazards().observe(this, hazards -> {
            if (hazards.isEmpty()) {
                hazardViewModel.addHazard(new Hazard("Broken Streetlight", "Dark alleyway near main st", 40.71, -74.00, "", System.currentTimeMillis()));
            } else {
                HazardAdapter adapter = new HazardAdapter(hazards);
                rvRecent.setAdapter(adapter);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCurrentLocation();
    }

    private void updateCurrentLocation() {
        if (androidx.core.app.ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                    try {
                        List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                        if (addresses != null && !addresses.isEmpty()) {
                            String city = addresses.get(0).getLocality();
                            String state = addresses.get(0).getAdminArea();
                            tvLocation.setText("Current Location: " + (city != null ? city : "") + (state != null ? ", " + state : ""));
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });
        }
    }
}
