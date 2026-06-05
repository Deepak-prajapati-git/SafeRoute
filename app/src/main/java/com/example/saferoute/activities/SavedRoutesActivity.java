package com.example.saferoute.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.saferoute.R;
import com.example.saferoute.adapters.RouteAdapter;
import com.example.saferoute.database.DatabaseHelper;
import com.example.saferoute.models.SavedRoute;

import java.util.List;

public class SavedRoutesActivity extends AppCompatActivity {

    private RecyclerView rvRoutes;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_routes);

        dbHelper = new DatabaseHelper(this);
        rvRoutes = findViewById(R.id.rv_saved_routes);
        rvRoutes.setLayoutManager(new LinearLayoutManager(this));

        loadRoutes();
    }

    private void loadRoutes() {
        List<SavedRoute> routes = dbHelper.getAllRoutes();
        if (routes.isEmpty()) {
            // Add dummy route if empty
            dbHelper.addRoute(new SavedRoute("Home to Office", 40.71, -74.00, 40.75, -73.98, 85));
            routes = dbHelper.getAllRoutes();
        }
        RouteAdapter adapter = new RouteAdapter(routes);
        rvRoutes.setAdapter(adapter);
    }
}
