package hr.algebra.kompassgo._interface;

// How long a trip takes for one way of travelling (SCRUM-81, Strategy pattern)
public interface TravelTimeStrategy {
    int minutes(double distanceKm);
}
