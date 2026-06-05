package com.example.saferoute.activities;

import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.saferoute.R;
import com.example.saferoute.database.DatabaseHelper;
import com.example.saferoute.models.Hazard;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        dbHelper = new DatabaseHelper(this);

        setupPieChart();
        setupBarChart();
    }

    private void setupPieChart() {
        PieChart pieChart = findViewById(R.id.pie_chart);
        List<Hazard> hazards = dbHelper.getAllHazards();
        
        Map<String, Integer> typeCounts = new HashMap<>();
        for (Hazard h : hazards) {
            typeCounts.put(h.getType(), typeCounts.getOrDefault(h.getType(), 0) + 1);
        }

        List<PieEntry> entries = new ArrayList<>();
        if (typeCounts.isEmpty()) {
            entries.add(new PieEntry(100, "No Hazards Reported"));
        } else {
            for (Map.Entry<String, Integer> entry : typeCounts.entrySet()) {
                entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            }
        }

        PieDataSet dataSet = new PieDataSet(entries, "Hazard Distribution");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Hazard Types");
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    private void setupBarChart() {
        BarChart barChart = findViewById(R.id.bar_chart);
        List<BarEntry> entries = new ArrayList<>();
        
        // This is a placeholder for real historical safety data if we had it
        // For now, let's show hazards per week (mocking some data)
        entries.add(new BarEntry(0, 5));
        entries.add(new BarEntry(1, 8));
        entries.add(new BarEntry(2, 3));
        entries.add(new BarEntry(3, dbHelper.getAllHazards().size()));

        BarDataSet dataSet = new BarDataSet(entries, "Hazards Over Time");
        dataSet.setColor(Color.parseColor("#38BDF8"));
        dataSet.setValueTextColor(Color.WHITE);

        BarData data = new BarData(dataSet);
        barChart.setData(data);
        barChart.getDescription().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate();
    }
}
