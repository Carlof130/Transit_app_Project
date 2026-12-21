package com.transit.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.transit.model.Edge;
import org.junit.jupiter.api.Test;

class EdgeTest {

    @Test
    void anEdgeIsNormalizedSoThatAIsSmallerThanB() {
        Edge edge = new Edge(5, 2);

        assertEquals(2, edge.a());
        assertEquals(5, edge.b());
    }

    @Test
    void anEdgeFromANodeToItselfIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Edge(3, 3));
    }
}