package com.example.saferoute.services;

import com.example.saferoute.models.Hazard;
import com.example.saferoute.models.PlaceSuggestion;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Query;

public interface ApiService {
    @GET("hazards")
    Call<List<Hazard>> getGlobalHazards();

    @Headers("User-Agent: SafeRoute-Android-App")
    @GET("https://nominatim.openstreetmap.org/search?format=json&addressdetails=1&limit=10&countrycodes=in")
    Call<List<PlaceSuggestion>> searchPlaces(@Query("q") String query);

    @GET("https://router.project-osrm.org/route/v1/{profile}/{coords}?overview=full&alternatives=true")
    Call<com.example.saferoute.models.RouteResponse> getRoute(
            @retrofit2.http.Path("profile") String profile,
            @retrofit2.http.Path("coords") String coords
    );
}
