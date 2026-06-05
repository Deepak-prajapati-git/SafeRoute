package com.example.saferoute.models;

public class Hazard {
    private int id;
    private String type;
    private String description;
    private double latitude;
    private double longitude;
    private String imagePath;
    private long timestamp;

    public Hazard(int id, String type, String description, double latitude, double longitude, String imagePath, long timestamp) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.imagePath = imagePath;
        this.timestamp = timestamp;
    }

    public Hazard(String type, String description, double latitude, double longitude, String imagePath, long timestamp) {
        this.type = type;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.imagePath = imagePath;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getImagePath() { return imagePath; }
    public long getTimestamp() { return timestamp; }
}
