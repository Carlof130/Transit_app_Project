package com.transit.trip;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.transit.model.Time;
import org.junit.jupiter.api.Test;

class FaresZeroTest {

    @Test
    void anUberRideWithAllFaresAtZeroIsFree() {
        Fares fares = new Fares(0, 0, 0);

        assertEquals(0, fares.uberRideCents(10L * Time.TICKS_PER_SIM_MINUTE));
        assertEquals(0, fares.busTripCents());
    }

    @Test
    void anUberRideOfZeroMinutesCostsOnlyTheBase() {
        Fares fares = new Fares(350, 300, 60);

        assertEquals(300, fares.uberRideCents(0));
    }
}