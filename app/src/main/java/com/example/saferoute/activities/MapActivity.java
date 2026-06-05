package com.example.saferoute.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.saferoute.R;
import com.example.saferoute.adapters.SuggestionAdapter;
import com.example.saferoute.database.DatabaseHelper;
import com.example.saferoute.models.Hazard;
import com.example.saferoute.models.PlaceSuggestion;
import com.example.saferoute.utils.ApiClient;
import com.example.saferoute.utils.SafetyScoringEngine;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;
import android.graphics.Color;
import java.util.Locale;
import com.example.saferoute.models.RouteResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapActivity extends AppCompatActivity {

    private MapView map = null;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private Marker userMarker;
    private Marker destinationMarker;
    private Polyline currentRoadOverlay;
    private DatabaseHelper dbHelper;
    private RecyclerView rvSuggestions;
    private SuggestionAdapter suggestionAdapter;
    private List<PlaceSuggestion> suggestionList = new ArrayList<>();
    private String currentProfile = "driving";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this));
        Configuration.getInstance().setUserAgentValue("SafeRoute-Android-App");

        setContentView(R.layout.activity_map);

        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        map = findViewById(R.id.mapview);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.getController().setZoom(17.5);
        
        // Google Maps-like features
        map.setTilesScaledToDpi(true);
        map.setFlingEnabled(true);
        
        // Enable Rotation
        org.osmdroid.views.overlay.gestures.RotationGestureOverlay mRotationGestureOverlay = new org.osmdroid.views.overlay.gestures.RotationGestureOverlay(map);
        mRotationGestureOverlay.setEnabled(true);
        map.getOverlays().add(mRotationGestureOverlay);

        userMarker = new Marker(map);
        userMarker.setIcon(getResources().getDrawable(android.R.drawable.ic_menu_mylocation, getTheme()));
        userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
        userMarker.setTitle("You are here");

        rvSuggestions = findViewById(R.id.rv_suggestions);
        rvSuggestions.setLayoutManager(new LinearLayoutManager(this));
        suggestionAdapter = new SuggestionAdapter(suggestionList, this::onSuggestionSelected);
        rvSuggestions.setAdapter(suggestionAdapter);

        EditText etSearch = findViewById(R.id.et_search);
        setupSearchAutocomplete(etSearch);

        setupTransportModes();

        findViewById(R.id.btn_safe_route).setOnClickListener(v -> calculateRoute(true));
        findViewById(R.id.btn_fast_route).setOnClickListener(v -> calculateRoute(false));

        setupLocationUpdates();
        requestLocationPermissions();
        displayHazardsOnMap();

        findViewById(R.id.fab_my_location).setOnClickListener(v -> {
            if (userMarker.getPosition() != null) {
                map.getController().animateTo(userMarker.getPosition());
                map.setMapOrientation(0);
                map.getController().setZoom(17.5);
            } else {
                Toast.makeText(this, "Acquiring location...", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupTransportModes() {
        View.OnClickListener modeListener = v -> {
            findViewById(R.id.btn_mode_car).setAlpha(0.5f);
            findViewById(R.id.btn_mode_bike).setAlpha(0.5f);
            findViewById(R.id.btn_mode_walk).setAlpha(0.5f);
            v.setAlpha(1.0f);

            if (v.getId() == R.id.btn_mode_car) currentProfile = "driving";
            else if (v.getId() == R.id.btn_mode_bike) currentProfile = "cycling";
            else if (v.getId() == R.id.btn_mode_walk) currentProfile = "walking";
            
            if (destinationMarker != null) calculateRoute(false);
        };

        findViewById(R.id.btn_mode_car).setOnClickListener(modeListener);
        findViewById(R.id.btn_mode_bike).setOnClickListener(modeListener);
        findViewById(R.id.btn_mode_walk).setOnClickListener(modeListener);
        findViewById(R.id.btn_mode_car).setAlpha(1.0f);
    }

    private void setupSearchAutocomplete(EditText etSearch) {
        etSearch.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) rvSuggestions.setVisibility(View.GONE);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            private final Handler handler = new Handler();
            private Runnable runnable;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (runnable != null) handler.removeCallbacks(runnable);
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() >= 2) {
                    runnable = () -> fetchSuggestions(s.toString());
                    handler.postDelayed(runnable, 500); // Debounce 500ms
                } else {
                    rvSuggestions.setVisibility(View.GONE);
                }
            }
        });
    }

    private void fetchSuggestions(String query) {
        findViewById(R.id.pb_search).setVisibility(View.VISIBLE);
        ApiClient.getService().searchPlaces(query).enqueue(new Callback<List<PlaceSuggestion>>() {
            @Override
            public void onResponse(Call<List<PlaceSuggestion>> call, Response<List<PlaceSuggestion>> response) {
                findViewById(R.id.pb_search).setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    suggestionList.clear();
                    suggestionList.addAll(response.body());
                    suggestionAdapter.notifyDataSetChanged();
                    
                    if (suggestionList.isEmpty()) {
                        rvSuggestions.setVisibility(View.GONE);
                    } else {
                        rvSuggestions.setVisibility(View.VISIBLE);
                        rvSuggestions.bringToFront(); // Ensure it's on top
                    }
                } else {
                    rvSuggestions.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<PlaceSuggestion>> call, Throwable t) {
                findViewById(R.id.pb_search).setVisibility(View.GONE);
                rvSuggestions.setVisibility(View.GONE);
                Toast.makeText(MapActivity.this, "Search failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onSuggestionSelected(PlaceSuggestion suggestion) {
        rvSuggestions.setVisibility(View.GONE);
        EditText etSearch = findViewById(R.id.et_search);
        etSearch.clearFocus();
        etSearch.setText(suggestion.getDisplayName());
        
        // Hide keyboard
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);

        double lat = Double.parseDouble(suggestion.getLat());
        double lon = Double.parseDouble(suggestion.getLon());
        GeoPoint point = new GeoPoint(lat, lon);

        map.getController().animateTo(point);
        map.getController().setZoom(18.5); // Zoom in closer like Google Maps

        if (destinationMarker != null) map.getOverlays().remove(destinationMarker);
        destinationMarker = new Marker(map);
        destinationMarker.setPosition(point);
        destinationMarker.setTitle(suggestion.getDisplayName());
        destinationMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        
        // Make destination marker red like Google Maps
        destinationMarker.setIcon(getResources().getDrawable(android.R.drawable.ic_delete, getTheme())); 
        
        map.getOverlays().add(destinationMarker);
        map.invalidate();
        
        // Auto-calculate the fast route once a place is selected
        calculateRoute(false);
    }

    private void calculateRoute(boolean preferSafe) {
        if (userMarker.getPosition() == null || destinationMarker == null) {
            Toast.makeText(this, "Please set both current location and destination", Toast.LENGTH_SHORT).show();
            return;
        }

        GeoPoint start = userMarker.getPosition();
        GeoPoint end = destinationMarker.getPosition();
        String coords = start.getLongitude() + "," + start.getLatitude() + ";" + 
                       end.getLongitude() + "," + end.getLatitude();

        ApiClient.getService().getRoute(currentProfile, coords).enqueue(new Callback<RouteResponse>() {
            @Override
            public void onResponse(Call<RouteResponse> call, Response<RouteResponse> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().getRoutes().isEmpty()) {
                    RouteResponse.Route bestRoute = response.body().getRoutes().get(0);
                    
                    if (preferSafe && response.body().getRoutes().size() > 1) {
                        int highestScore = -1;
                        for (RouteResponse.Route r : response.body().getRoutes()) {
                            int score = calculateSafetyScoreForPoints(decodePolyline(r.getGeometry()));
                            if (score > highestScore) {
                                highestScore = score;
                                bestRoute = r;
                            }
                        }
                    }
                    
                    drawRoute(bestRoute, preferSafe);
                } else {
                    Toast.makeText(MapActivity.this, "Failed to get route", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RouteResponse> call, Throwable t) {
                Toast.makeText(MapActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void drawRoute(RouteResponse.Route route, boolean preferSafe) {
        if (currentRoadOverlay != null) map.getOverlays().remove(currentRoadOverlay);

        List<GeoPoint> routePoints = decodePolyline(route.getGeometry());
        currentRoadOverlay = new Polyline(map);
        currentRoadOverlay.setPoints(routePoints);
        currentRoadOverlay.getOutlinePaint().setStrokeWidth(18.0f); // Thicker line
        currentRoadOverlay.getOutlinePaint().setStrokeCap(android.graphics.Paint.Cap.ROUND);
        currentRoadOverlay.getOutlinePaint().setStrokeJoin(android.graphics.Paint.Join.ROUND);

        int safetyScore = calculateSafetyScoreForPoints(routePoints);
        
        if (preferSafe && safetyScore < 60) {
            currentRoadOverlay.getOutlinePaint().setColor(Color.parseColor("#F43F5E"));
        } else if (preferSafe) {
            currentRoadOverlay.getOutlinePaint().setColor(Color.parseColor("#10B981")); // Green for safe route
        } else {
            currentRoadOverlay.getOutlinePaint().setColor(Color.parseColor("#4285F4")); // Google Blue
        }

        map.getOverlays().add(currentRoadOverlay);
        
        // Auto-zoom to fit the entire route
        if (!routePoints.isEmpty()) {
            GeoPoint start = routePoints.get(0);
            GeoPoint end = routePoints.get(routePoints.size() - 1);
            map.getController().animateTo(new GeoPoint(
                (start.getLatitude() + end.getLatitude()) / 2,
                (start.getLongitude() + end.getLongitude()) / 2
            ));
        }

        map.invalidate();

        TextView tvRouteInfo = findViewById(R.id.tv_route_info);
        TextView tvSafetyScore = findViewById(R.id.tv_safety_score);

        String distance = String.format(Locale.getDefault(), "%.2f km", route.getDistance() / 1000);
        
        long totalSeconds = (long) route.getDuration();
        long days = totalSeconds / 86400;
        long hours = (totalSeconds % 86400) / 3600;
        long minutes = (totalSeconds % 3600) / 60;

        String timeStr = "";
        if (days > 0) timeStr += days + "d ";
        if (hours > 0) timeStr += hours + "h ";
        timeStr += minutes + "m";

        tvRouteInfo.setText("Distance: " + distance + " | Time: " + timeStr);

        tvSafetyScore.setText("Safety Score: " + safetyScore + " (" + SafetyScoringEngine.getSafetyRating(safetyScore) + ")");
        tvSafetyScore.setTextColor(safetyScore >= 70 ? Color.parseColor("#10B981") :
                (safetyScore >= 40 ? Color.parseColor("#F59E0B") : Color.parseColor("#F43F5E")));
    }

    private List<GeoPoint> decodePolyline(String encoded) {
        List<GeoPoint> poly = new ArrayList<>();
        int index = 0, len = encoded.length();
        int lat = 0, lng = 0;

        while (index < len) {
            int b, shift = 0, result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlat = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lat += dlat;

            shift = 0;
            result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlng = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lng += dlng;

            GeoPoint p = new GeoPoint((double) lat / 1E5, (double) lng / 1E5);
            poly.add(p);
        }
        return poly;
    }

    private int calculateSafetyScoreForPoints(List<GeoPoint> points) {
        List<Hazard> hazards = dbHelper.getAllHazards();
        int hazardsFound = 0;
        for (int i = 0; i < points.size(); i += 10) { // Check every 10th point for performance
            GeoPoint p = points.get(i);
            for (Hazard h : hazards) {
                double dist = p.distanceToAsDouble(new GeoPoint(h.getLatitude(), h.getLongitude()));
                if (dist < 150) hazardsFound++;
            }
        }
        return SafetyScoringEngine.calculateScore(85, 4, hazardsFound);
    }

    private void setupLocationUpdates() {
        locationCallback = new LocationCallback() {
            private boolean firstLocation = true;

            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                for (Location location : locationResult.getLocations()) {
                    GeoPoint userPoint = new GeoPoint(location.getLatitude(), location.getLongitude());
                    userMarker.setPosition(userPoint);
                    
                    // Rotate user marker based on bearing for "navigation" feel
                    if (location.hasBearing()) {
                        userMarker.setRotation(360 - location.getBearing());
                        map.setMapOrientation(location.getBearing()); // Rotate map
                    }

                    if (!map.getOverlays().contains(userMarker)) {
                        map.getOverlays().add(userMarker);
                    }
                    
                    if (firstLocation) {
                        map.getController().setCenter(userPoint);
                        map.getController().setZoom(17.5);
                        firstLocation = false;
                    }
                    map.invalidate();
                }
            }
        };
    }

    private void requestLocationPermissions() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            startLocationUpdates();
        }
    }

    private void startLocationUpdates() {
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
                .setMinUpdateIntervalMillis(2000)
                .build();

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null);
        }
    }

    private void displayHazardsOnMap() {
        List<Hazard> hazards = dbHelper.getAllHazards();
        for (Hazard hazard : hazards) {
            Marker hazardMarker = new Marker(map);
            hazardMarker.setPosition(new GeoPoint(hazard.getLatitude(), hazard.getLongitude()));
            hazardMarker.setTitle(hazard.getType());
            hazardMarker.setSnippet(hazard.getDescription());
            
            // Set marker color based on type/risk (simplified)
            hazardMarker.setIcon(getResources().getDrawable(android.R.drawable.ic_dialog_alert, getTheme()));
            map.getOverlays().add(hazardMarker);
        }
        map.invalidate();
    }

    private void calculateSafetyForCurrentView() {
        GeoPoint center = (GeoPoint) map.getMapCenter();
        List<Hazard> hazards = dbHelper.getAllHazards();
        int hazardsInRange = 0;
        
        for (Hazard h : hazards) {
            double distance = center.distanceToAsDouble(new GeoPoint(h.getLatitude(), h.getLongitude()));
            if (distance < 1000) { // 1km range
                hazardsInRange++;
            }
        }

        int score = SafetyScoringEngine.calculateScore(75, 3, hazardsInRange);
        TextView tvSafety = findViewById(R.id.tv_safety_score);
        tvSafety.setText("Area Safety Score: " + score + " (" + SafetyScoringEngine.getSafetyRating(score) + ")");
        
        if (score >= 70) tvSafety.setTextColor(getResources().getColor(R.color.safe_green, getTheme()));
        else if (score >= 40) tvSafety.setTextColor(getResources().getColor(R.color.moderate_yellow, getTheme()));
        else tvSafety.setTextColor(getResources().getColor(R.color.danger, getTheme()));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdates();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        map.onResume();
        startLocationUpdates();
    }

    @Override
    protected void onPause() {
        super.onPause();
        map.onPause();
        fusedLocationClient.removeLocationUpdates(locationCallback);
    }
}
