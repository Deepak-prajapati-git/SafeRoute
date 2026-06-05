package com.example.saferoute.models;

public class SavedRoute {
    private int id;
    private String routeName;
    private double startLat;
    private double startLng;
    private double endLat;
    private double endLng;
    private float safetyScore;

    public SavedRoute(int id, String routeName, double startLat, double startLng, double endLat, double endLng, float safetyScore) {
        this.id = id;
        this.routeName = routeName;
        this.startLat = startLat;
        this.startLng = startLng;
        this.endLat = endLat;
        this.endLng = endLng;
        this.safetyScore = safetyScore;
    }

    public SavedRoute(String routeName, double startLat, double startLng, double endLat, double endLng, float safetyScore) {
        this.routeName = routeName;
        this.startLat = startLat;
        this.startLng = startLng;
        this.endLat = endLat;
        this.endLng = endLng;
        this.safetyScore = safetyScore;
    }

    public int getId() { return id; }
    public String getRouteName() { return routeName; }
    public double getStartLat() { return startLat; }
    public double getStartLng() { return startLng; }
    public double getEndLat() { return endLat; }
    public double getEndLng() { return endLng; }
    public float getSafetyScore() { return safetyScore; }
}
