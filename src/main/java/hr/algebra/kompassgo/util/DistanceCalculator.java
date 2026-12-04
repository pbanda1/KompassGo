package hr.algebra.kompassgo.util;

import hr.algebra.kompassgo.model.value.Coordinates;

// Distance between two points without any external service (SCRUM-80)
public final class DistanceCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;

    // Roads are never straight: road distance is about 30 % longer than straight line
    static final double ROAD_FACTOR = 1.3;

    private DistanceCalculator() {
    }

    // Straight-line ("as the crow flies") distance, Haversine formula
    public static double straightLineKm(Coordinates from, Coordinates to) {
        double dLat = Math.toRadians(to.latitude() - from.latitude());
        double dLon = Math.toRadians(to.longitude() - from.longitude());
        double lat1 = Math.toRadians(from.latitude());
        double lat2 = Math.toRadians(to.latitude());

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.sqrt(a));
    }

    // Estimated distance on roads
    public static double roadKm(Coordinates from, Coordinates to) {
        return straightLineKm(from, to) * ROAD_FACTOR;
    }
}