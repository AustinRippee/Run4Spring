package com.austinrippee.run4spring.mileagetracker;

public class Bike extends Activity {

    private final double distance;

    public Bike(long id, double distance, String title, int minHeartRate, String duration,
                int maxHeartRate, int avgHeartRate, int caloriesBurned) {
        super(id, "bike", title, minHeartRate, duration, maxHeartRate, avgHeartRate, caloriesBurned);
        this.distance = distance;
    }

    public double getDistance() { return distance; }
}