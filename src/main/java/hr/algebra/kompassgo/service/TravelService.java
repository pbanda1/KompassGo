package hr.algebra.kompassgo.service;

import hr.algebra.kompassgo._interface.GeoLocator;
import hr.algebra.kompassgo._interface.TravelTimeStrategy;
import hr.algebra.kompassgo.adapter.NominatimGeoLocatorAdapter;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Location;
import hr.algebra.kompassgo.model.enums.TravelMode;
import hr.algebra.kompassgo.model.value.Coordinates;
import hr.algebra.kompassgo.model.value.TravelEstimate;
import hr.algebra.kompassgo.proxy.CachingGeoLocatorProxy;
import hr.algebra.kompassgo.strategy.BicycleStrategy;
import hr.algebra.kompassgo.strategy.CarStrategy;
import hr.algebra.kompassgo.strategy.PublicTransportStrategy;
import hr.algebra.kompassgo.strategy.WalkingStrategy;
import hr.algebra.kompassgo.util.DistanceCalculator;

import java.time.LocalDateTime;
import java.util.Map;

// Estimates how long it takes to get from one location to another (SCRUM-85)
public class TravelService {

    private final GeoLocator geoLocator;
    private final Map<TravelMode, TravelTimeStrategy> strategies;

    public TravelService(GeoLocator geoLocator, Map<TravelMode, TravelTimeStrategy> strategies) {
        this.geoLocator = geoLocator;
        this.strategies = Map.copyOf(strategies);
    }

    // Real wiring used by the app: Nominatim behind a cache + one strategy per travel mode
    public static TravelService createDefault() {
        GeoLocator geoLocator = new CachingGeoLocatorProxy(new NominatimGeoLocatorAdapter());
        return new TravelService(geoLocator, Map.of(
                TravelMode.WALKING, new WalkingStrategy(),
                TravelMode.BICYCLE, new BicycleStrategy(),
                TravelMode.PUBLIC_TRANSPORT, new PublicTransportStrategy(),
                TravelMode.CAR, new CarStrategy()
        ));
    }

    public TravelEstimate estimate(Location from, Location to, TravelMode mode) {
        return estimate(from, to, mode, null);
    }

    public TravelEstimate estimate(Location from, Location to, TravelMode mode, LocalDateTime departure) {
        if (from == null || to == null) {
            throw new ValidationException("Odaberi početnu i krajnju lokaciju.");
        }
        if (mode == null) {
            throw new ValidationException("Odaberi način prijevoza.");
        }
        TravelTimeStrategy strategy = strategies.get(mode);
        if (strategy == null) {
            throw new IllegalStateException("No travel time strategy for " + mode);
        }

        double distanceKm = 0;
        int minutes = 0;
        if (from.getId() != to.getId()) { // same location: no travelling
            Coordinates start = geoLocator.locate(requireAddress(from));
            Coordinates end = geoLocator.locate(requireAddress(to));
            distanceKm = DistanceCalculator.roadKm(start, end);
            minutes = strategy.minutes(distanceKm);
        }

        return TravelEstimate.builder()
                .from(from)
                .to(to)
                .mode(mode)
                .distanceKm(distanceKm)
                .minutes(minutes)
                .departure(departure)
                .build();
    }

    private String requireAddress(Location location) {
        String address = location.getAddress();
        if (address == null || address.isBlank()) {
            throw new ValidationException("Lokacija \"" + location.getName() + "\" nema adresu, pa se putovanje ne može izračunati.");
        }
        return address;
    }
}