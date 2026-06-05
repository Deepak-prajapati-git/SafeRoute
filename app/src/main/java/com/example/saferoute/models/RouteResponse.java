package com.example.saferoute.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RouteResponse {
    @SerializedName("routes")
    private List<Route> routes;

    public List<Route> getRoutes() { return routes; }

    public static class Route {
        @SerializedName("geometry")
        private String geometry;
        
        @SerializedName("distance")
        private double distance; // meters
        
        @SerializedName("duration")
        private double duration; // seconds

        public String getGeometry() { return geometry; }
        public double getDistance() { return distance; }
        public double getDuration() { return duration; }
    }
}
