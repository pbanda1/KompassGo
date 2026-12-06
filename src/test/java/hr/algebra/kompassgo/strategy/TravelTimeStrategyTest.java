package hr.algebra.kompassgo.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TravelTimeStrategyTest {

    @Test
    void walking_10km_takes120min() {
        assertEquals(120, new WalkingStrategy().minutes(10));
    }

    @Test
    void bicycle_10km_takes40min() {
        assertEquals(40, new BicycleStrategy().minutes(10));
    }

    @Test
    void publicTransport_10km_takes30minPlusWaiting() {
        assertEquals(35, new PublicTransportStrategy().minutes(10));
    }

    @Test
    void car_10km_takes18minPlusParking() {
        assertEquals(23, new CarStrategy().minutes(10));
    }

    @Test
    void walking_shortDistance_roundsUp() {
        assertEquals(2, new WalkingStrategy().minutes(0.1));
    }

    @Test
    void sameDistance_differentStrategies_giveDifferentTimes() {
        double km = 10;

        assertTrue(new CarStrategy().minutes(km) < new WalkingStrategy().minutes(km));
        assertTrue(new BicycleStrategy().minutes(km) < new WalkingStrategy().minutes(km));
    }
}