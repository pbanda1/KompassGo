package hr.algebra.kompassgo.strategy;

import hr.algebra.kompassgo._interface.TravelTimeStrategy;

// Bicycle: 15 km/h
public class BicycleStrategy implements TravelTimeStrategy {

    private static final double SPEED_KMH = 15.0;

    @Override
    public int minutes(double distanceKm) {
        return (int) Math.ceil(distanceKm / SPEED_KMH * 60);
    }
}