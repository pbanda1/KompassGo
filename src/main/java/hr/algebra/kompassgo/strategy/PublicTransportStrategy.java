package hr.algebra.kompassgo.strategy;

import hr.algebra.kompassgo._interface.TravelTimeStrategy;

// Public transport: 20 km/h on average, plus waiting at the stop
public class PublicTransportStrategy implements TravelTimeStrategy {

    private static final double SPEED_KMH = 20.0;
    private static final int WAITING_MIN = 5;

    @Override
    public int minutes(double distanceKm) {
        return (int) Math.ceil(distanceKm / SPEED_KMH * 60) + WAITING_MIN;
    }
}