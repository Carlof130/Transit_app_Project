package com.transit.agent;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VehicleViewTest {

    private static VehicleView bus(int passengers, int capacity) {
        return new VehicleView("14A", VehicleView.Kind.BUS, 14, 0, 0, 0, 0, passengers, capacity, true);
    }

    @Test
    void aBusIsFullWhenItHasAsManyPassengersAsSeats() {
        assertTrue(bus(5, 5).isFull());
    }

    @Test
    void aBusWithAFreeSeatIsNotFull() {
        assertFalse(bus(4, 5).isFull());
    }
}