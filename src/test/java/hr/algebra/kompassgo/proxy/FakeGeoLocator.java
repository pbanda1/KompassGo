package hr.algebra.kompassgo.proxy;

import hr.algebra.kompassgo._interface.GeoLocator;
import hr.algebra.kompassgo.exception.TravelServiceException;
import hr.algebra.kompassgo.model.value.Coordinates;

// Fake GeoLocator for tests: no internet, always the same point, counts how often it was asked
class FakeGeoLocator implements GeoLocator {

    private int calls = 0;
    private boolean offline = false;

    @Override
    public Coordinates locate(String address) {
        calls++;
        if (offline) {
            throw new TravelServiceException("Servis za putovanja ne odgovara.");
        }
        return new Coordinates(45.8, 15.9);
    }

    int getCalls() {
        return calls;
    }

    void setOffline(boolean offline) {
        this.offline = offline;
    }
}