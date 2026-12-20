package com.transit.engine;

import com.transit.agent.CustomerView;
import com.transit.model.TestMaps;
import com.transit.settings.Settings;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SnapshotTest {

    @Test
    void countsWaitingBusCustomersByLineAndIgnoresUbers() {
        Simulation simulation = new Simulation(TestMaps.defaultCity(), Settings.defaults());
        for (int i = 0; i < 1_000; i++) {
            simulation.tick();
        }

        Snapshot snapshot = simulation.snapshot();
        Map<Integer, Integer> byLine = snapshot.waitingByLine();

        long expectedBusWaiting = snapshot.waiting().stream()
                .filter(c -> c.mode() == CustomerView.Mode.BUS)
                .count();
        long counted = byLine.values().stream().mapToInt(Integer::intValue).sum();

        assertTrue(expectedBusWaiting > 0, "expected waiting bus customers during simulation");
        assertEquals(expectedBusWaiting, counted);
        assertFalse(byLine.containsKey(0), "Uber customers (line 0) must not be counted");
        assertThrows(UnsupportedOperationException.class, () -> byLine.put(999, 1));
    }
}
