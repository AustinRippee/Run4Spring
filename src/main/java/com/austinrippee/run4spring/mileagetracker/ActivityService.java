package com.austinrippee.run4spring.mileagetracker;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ActivityService {

    private final List<Activity> activities = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public List<Activity> getAll() {
        return Collections.unmodifiableList(activities);
    }

    public Activity add(ActivityRequest request) {
        Activity activity = createActivity(nextId.getAndIncrement(), request);
        activities.add(activity);
        return activity;
    }

    public boolean delete(long id) {
        return activities.removeIf(activity -> activity.getId() == id);
    }

    private Activity createActivity(long id, ActivityRequest request) {
        double distance = request.distance() != null ? request.distance() : 0.0;
        return switch (request.type().toLowerCase()) {
            case "run" -> new Run(
                    id, distance, request.avgPace() != null ? request.avgPace() : "",
                    request.title(), request.duration(),
                    request.minHeartRate(), request.maxHeartRate(),
                    request.avgHeartRate(), request.caloriesBurned()
            );
            case "swim" -> new Swim(id, distance, request.title(), request.minHeartRate(),
                    request.duration(), request.maxHeartRate(),
                    request.avgHeartRate(), request.caloriesBurned());
            case "bike" -> new Bike(id, distance, request.title(), request.minHeartRate(),
                    request.duration(), request.maxHeartRate(),
                    request.avgHeartRate(), request.caloriesBurned());
            case "walk" -> new Walk(id, distance, request.title(), request.minHeartRate(),
                    request.duration(), request.maxHeartRate(),
                    request.avgHeartRate(), request.caloriesBurned());
            case "lifting" -> new Lifting(id, request.title(), request.minHeartRate(),
                    request.duration(), request.maxHeartRate(),
                    request.avgHeartRate(), request.caloriesBurned());
            default -> throw new IllegalArgumentException("Unknown activity type: " + request.type()
                    + ". Valid: run, swim, bike, walk, lifting");
        };
    }
}