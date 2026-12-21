package com.transit.engine;

import com.transit.agent.VehicleView;

import java.util.List;

/** Occupation de la flotte de bus, calculée en un seul parcours. */
public record Occupancy(double averageRate, String busiestId, int busiestPassengers, int busiestCapacity) {

    /** Aucun bus : occupation nulle. */
    public static final Occupancy NONE = new Occupancy(0, "-", 0, 0);

    public static Occupancy of(List<VehicleView> vehicles) {
        long passengers = 0;
        long seats = 0;
        VehicleView busiest = null;
        for (VehicleView v : vehicles) {
            if (v.kind() != VehicleView.Kind.BUS) {
                continue;
            }
            passengers += v.passengers();
            seats += v.capacity();
            if (busiest == null || v.passengers() > busiest.passengers()) {
                busiest = v;
            }
        }
        if (busiest == null || seats == 0) {
            return NONE;
        }
        return new Occupancy((double) passengers / seats, busiest.id(),
                busiest.passengers(), busiest.capacity());
    }
}