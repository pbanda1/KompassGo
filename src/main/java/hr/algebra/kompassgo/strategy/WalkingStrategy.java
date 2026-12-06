package hr.algebra.kompassgo.strategy;

import hr.algebra.kompassgo._interface.TravelTimeStrategy;

// Walking: 5 km/h
public class WalkingStrategy implements TravelTimeStrategy {

    private static final double SPEED_KMH = 5.0;

    @Override
    public int minutes(double distanceKm) {
        return (int) Math.ceil(distanceKm / SPEED_KMH * 60);
    }
}