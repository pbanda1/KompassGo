package hr.algebra.kompassgo.util;

import hr.algebra.kompassgo.model.value.Coordinates;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DistanceCalculatorTest {

    private static final Coordinates ZAGREB = new Coordinates(45.8150, 15.9819);
    private static final Coordinates SPLIT = new Coordinates(43.5081, 16.4402);

    @Test
    void straightLineKm_zagrebToSplit_isAbout259() {
        assertEquals(259, DistanceCalculator.straightLineKm(ZAGREB, SPLIT), 2);
    }

    @Test
    void straightLineKm_samePoint_isZero() {
        assertEquals(0, DistanceCalculator.straightLineKm(ZAGREB, ZAGREB), 0.0001);
    }

    @Test
    void straightLineKm_isSameInBothDirections() {
        assertEquals(DistanceCalculator.straightLineKm(ZAGREB, SPLIT),
                DistanceCalculator.straightLineKm(SPLIT, ZAGREB), 0.0001);
    }

    @Test
    void roadKm_isLongerThanStraightLine() {
        double straight = DistanceCalculator.straightLineKm(ZAGREB, SPLIT);

        assertEquals(straight * 1.3, DistanceCalculator.roadKm(ZAGREB, SPLIT), 0.0001);
    }

    @Test
    void coordinates_invalidLatitude_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Coordinates(91, 15));
    }

    @Test
    void coordinates_invalidLongitude_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Coordinates(45, 181));
    }
}
