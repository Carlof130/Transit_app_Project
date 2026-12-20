package com.transit.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CityMapTest {

    @Test
    void identifiesTransferStopsAndTerminalsAccurately() {
        CityMap cross = TestMaps.cross();

        assertTrue(cross.isTransferStop(2));
        assertEquals(Set.of(5, 7), cross.linesAt(2));

        assertTrue(cross.isStop(0));
        assertFalse(cross.isTransferStop(0));

        assertFalse(cross.isStop(1));
        assertFalse(cross.isTransferStop(1));

        assertEquals(Set.of(0, 3, 5, 6), cross.terminals());
    }

    @Test
    void rejectsBusLineJumpingOverNonAdjacentNodes() {
        List<Node> nodes = List.of(
                new Node(0, 0, 0, Node.Type.INTERSECTION),
                new Node(1, 40, 0, Node.Type.INTERSECTION),
                new Node(2, 80, 0, Node.Type.INTERSECTION));
        List<Edge> edges = List.of(new Edge(0, 1), new Edge(1, 2));
        BusLine invalidLine = new BusLine(10, List.of(0, 2));

        assertThrows(IllegalArgumentException.class,
                () -> new CityMap(100, 100, nodes, edges, List.of(invalidLine)));
    }
}
