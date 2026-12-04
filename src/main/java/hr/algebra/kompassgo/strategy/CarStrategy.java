package hr.algebra.kompassgo.strategy;

import hr.algebra.kompassgo._interface.TravelTimeStrategy;

// Car: 35 km/h in the city, plus finding a parking spot
public class CarStrategy implements TravelTimeStrategy {

    private static final double SPEED_KMH = 35.0;
    private static final int PARKING_MIN = 5;

    @Override
    public int minutes(double distanceKm) {
        return (int) Math.ceil(distanceKm / SPEED_KMH * 60) + PARKING_MIN;
    }
}