package hr.algebra.kompassgo.model.value;

import hr.algebra.kompassgo.model.entity.Location;
import hr.algebra.kompassgo.model.enums.TravelMode;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TravelEstimateBuilderTest {

    private static final Location ALGEBRA = new Location(1, 2, "Algebra", "Ilica 242, Zagreb");
    private static final Location GYM = new Location(2, 2, "Gym Center", "Vukovarska 35, Zagreb");

    @Test
    void build_allFields_setsValues() {
        TravelEstimate estimate = TravelEstimate.builder()
                .from(ALGEBRA)
                .to(GYM)
                .mode(TravelMode.CAR)
                .distanceKm(4.1)
                .minutes(13)
                .build();

        assertEquals("Algebra", estimate.getFrom().getName());
        assertEquals("Gym Center", estimate.getTo().getName());
        assertEquals(TravelMode.CAR, estimate.getMode());
        assertEquals(4.1, estimate.getDistanceKm(), 0.0001);
        assertEquals(13, estimate.getMinutes());
    }

    @Test
    void build_withDeparture_calculatesArrival() {
        TravelEstimate estimate = validBuilder()
                .departure(LocalDateTime.of(2026, 12, 4, 14, 0))
                .build();

        assertEquals(LocalDateTime.of(2026, 12, 4, 14, 17), estimate.getArrival());
    }

    @Test
    void build_withoutDeparture_arrivalIsNull() {
        assertNull(validBuilder().build().getArrival());
    }

    @Test
    void build_withoutFrom_throws() {
        assertThrows(IllegalStateException.class, () -> validBuilder().from(null).build());
    }

    @Test
    void build_withoutMode_throws() {
        assertThrows(IllegalStateException.class, () -> validBuilder().mode(null).build());
    }

    @Test
    void build_withoutDistance_throws() {
        TravelEstimate.Builder builder = TravelEstimate.builder()
                .from(ALGEBRA).to(GYM).mode(TravelMode.WALKING).minutes(17);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void build_negativeMinutes_throws() {
        assertThrows(IllegalStateException.class, () -> validBuilder().minutes(-5).build());
    }

    // Builder with every required field set: 4.1 km, 17 min by public transport
    private TravelEstimate.Builder validBuilder() {
        return TravelEstimate.builder()
                .from(ALGEBRA)
                .to(GYM)
                .mode(TravelMode.PUBLIC_TRANSPORT)
                .distanceKm(4.1)
                .minutes(17);
    }
}