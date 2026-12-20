package com.transit.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CityMapTest {

    @Test
    void computesGraphSummaryOverIntersectionsOnly() {
        CityMap.GraphSummary street = TestMaps.street().graphSummary();
        assertEquals(1.5, street.averageDegree(), 1e-9);
        assertEquals(2, street.mostConnectedId());
        assertEquals(3, street.maxDegree());
        assertEquals(3, street.deadEnds());

        CityMap.GraphSummary cross = TestMaps.cross().graphSummary();
        assertEquals(10.0 / 6.0, cross.averageDegree(), 1e-9);
        assertEquals(2, cross.mostConnectedId());
        assertEquals(4, cross.maxDegree());
        assertEquals(4, cross.deadEnds());
    }
}
