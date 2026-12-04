package hr.algebra.kompassgo._interface;

import hr.algebra.kompassgo.model.value.Coordinates;

// Finds the coordinates of an address (SCRUM-83)
public interface GeoLocator {
    Coordinates locate(String address);
}