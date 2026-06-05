package com.example.saferoute.repositories;

import android.content.Context;

import com.example.saferoute.database.DatabaseHelper;
import com.example.saferoute.models.Hazard;

import java.util.List;

public class HazardRepository {
    private DatabaseHelper dbHelper;

    public HazardRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public List<Hazard> getAllHazards() {
        return dbHelper.getAllHazards();
    }

    public long addHazard(Hazard hazard) {
        return dbHelper.addHazard(hazard);
    }
}
