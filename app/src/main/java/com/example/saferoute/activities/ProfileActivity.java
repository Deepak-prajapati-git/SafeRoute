package com.example.saferoute.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.saferoute.R;
import com.example.saferoute.database.DatabaseHelper;

public class ProfileActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);

        setupStats();

        Button btnLogout = findViewById(R.id.btn_logout);
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void setupStats() {
        TextView tvReports = findViewById(R.id.tv_reports_count);
        TextView tvRoutes = findViewById(R.id.tv_routes_count);
        
        int reports = dbHelper.getAllHazards().size();
        int routes = dbHelper.getAllRoutes().size();
        
        tvReports.setText(String.valueOf(reports));
        tvRoutes.setText(String.valueOf(routes));
    }
}
