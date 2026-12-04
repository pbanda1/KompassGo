package hr.algebra.kompassgo.service;

import hr.algebra.kompassgo._interface.GeoLocator;
import hr.algebra.kompassgo.exception.TravelServiceException;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Location;
import hr.algebra.kompassgo.model.enums.TravelMode;
import hr.algebra.kompassgo.model.value.Coordinates;
import hr.algebra.kompassgo.model.value.TravelEstimate;
import hr.algebra.kompassgo.util.DistanceCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

// Tests TravelService without the internet: the GeoLocator and the strategies are lambdas
class TravelServiceTest {

    private static final Location ALGEBRA = new Location(1, 2, "Algebra", "Ilica 242, Zagreb");
    private static final Location GYM = new Location(2, 2, "Gym Center", "Vukovarska 35, Zagreb");
    private static final Location NO_ADDRESS = new Location(3, 2, "Doma", null);

    private static final Coordinates ALGEBRA_POINT = new Coordinates(45.8137, 15.9449);
    private static final Coordinates GYM_POINT = new Coordinates(45.8017, 15.9790);

    // fake GeoLocator: knows only two addresses
    private static final GeoLocator FAKE_LOCATOR = address -> switch (address) {
        case "Ilica 242, Zagreb" -> ALGEBRA_POINT;
        case "Vukovarska 35, Zagreb" -> GYM_POINT;
        default -> throw new TravelServiceException("Adresa nije pronađena: " + address);
    };

    private TravelService service;

    @BeforeEach
    void setUp() {
        // simple strategies with easy numbers: walking is always 100 min, car always 10 min
        service = new TravelService(FAKE_LOCATOR, Map.of(
                TravelMode.WALKING, km -> 100,
                TravelMode.CAR, km -> 10
        ));
    }

    @Test
    void estimate_returnsRoadDistanceAndMinutes() {
        TravelEstimate estimate = service.estimate(ALGEBRA, GYM, TravelMode.CAR);

        assertEquals(DistanceCalculator.roadKm(ALGEBRA_POINT, GYM_POINT), estimate.getDistanceKm(), 0.0001);
        assertEquals(10, estimate.getMinutes());
    }

    @Test
    void estimate_usesStrategyOfChosenMode() {
        assertEquals(100, service.estimate(ALGEBRA, GYM, TravelMode.WALKING).getMinutes());
        assertEquals(10, service.estimate(ALGEBRA, GYM, TravelMode.CAR).getMinutes());
    }

    @Test
    void estimate_withDeparture_setsArrival() {
        TravelEstimate estimate = service.estimate(ALGEBRA, GYM, TravelMode.CAR,
                LocalDateTime.of(2026, 12, 4, 14, 0));

        assertEquals(LocalDateTime.of(2026, 12, 4, 14, 10), estimate.getArrival());
    }

    @Test
    void estimate_sameLocation_isZeroAndNeedsNoAddress() {
        TravelEstimate estimate = service.estimate(NO_ADDRESS, NO_ADDRESS, TravelMode.CAR);

        assertEquals(0, estimate.getDistanceKm(), 0.0001);
        assertEquals(0, estimate.getMinutes());
    }

    @Test
    void estimate_locationWithoutAddress_throws() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> service.estimate(ALGEBRA, NO_ADDRESS, TravelMode.CAR));

        assertTrue(ex.getMessage().contains("Doma"));
    }

    @Test
    void estimate_noLocation_throws() {
        assertThrows(ValidationException.class, () -> service.estimate(null, GYM, TravelMode.CAR));
    }

    @Test
    void estimate_serviceOffline_throwsTravelServiceException() {
        TravelService offline = new TravelService(
                address -> { throw new TravelServiceException("Servis za putovanja ne odgovara."); },
                Map.of(TravelMode.CAR, km -> 10));

        assertThrows(TravelServiceException.class, () -> offline.estimate(ALGEBRA, GYM, TravelMode.CAR));
    }

    @Test
    void estimate_modeWithoutStrategy_throws() {
        assertThrows(IllegalStateException.class, () -> service.estimate(ALGEBRA, GYM, TravelMode.BICYCLE));
    }
}