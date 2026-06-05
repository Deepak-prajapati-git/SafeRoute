package com.example.saferoute.utils;

public class SafetyScoringEngine {

    /**
     * Safety Score = (Lighting * 0.4) + (Safe Hubs * 0.4) - (Hazards * 0.2)
     * Values normalized between 0 and 100.
     */
    public static int calculateScore(int lightingQuality, int safeHubsCount, int hazardsCount) {
        double score = (lightingQuality * 0.4) + (Math.min(safeHubsCount * 10, 100) * 0.4) - (Math.min(hazardsCount * 20, 100) * 0.2);
        
        // Ensure score is within 0-100
        int finalScore = (int) Math.max(0, Math.min(100, score));
        return finalScore;
    }

    public static String getSafetyRating(int score) {
        if (score >= 70) return "Safe";
        if (score >= 40) return "Moderate";
        return "Unsafe";
    }
}
