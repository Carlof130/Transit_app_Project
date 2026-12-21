package com.transit.trip;

import com.transit.graph.ShortestPath;
import com.transit.graph.ShortestPath.Step;
import com.transit.model.CityMap;
import com.transit.model.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoadsTest {

    @Test
    void returnsSingleNodeWhenOriginEqualsDestination() {
        CityMap street = TestMaps.street();
        assertEquals(List.of(2), Roads.bfsRoute(street, 2, 2));
    }

    @Test
    void findsExpectedRouteOnStreetMap() {
        CityMap street = TestMaps.street();
        assertEquals(List.of(4, 2, 1, 0), Roads.bfsRoute(street, 4, 0));
    }

    @Test
    void fastestRouteMatchesBfsOnCrossMap() {
        CityMap cross = TestMaps.cross();
        List<Integer> route = Roads.fastestRoute(cross, 0, 6);
        assertEquals(Roads.bfsRoute(cross, 0, 6), route);
        assertEquals(0, route.getFirst());
        assertEquals(6, route.getLast());
        assertEquals(5, route.size());
    }

    @Test
    void matchesDijkstraLengthOnHundredRandomTrips() {
        CityMap map = TestMaps.defaultCity();
        Random rng = new Random(42);
        int nodeCount = map.nodeCount();

        for (int i = 0; i < 100; i++) {
            int from = rng.nextInt(nodeCount);
            int to = rng.nextInt(nodeCount);

            List<Integer> bfs = Roads.bfsRoute(map, from, to);
            List<Integer> dijkstra = ShortestPath.find(List.of(from), n -> n == to, n -> steps(map, n))
                    .orElseThrow().nodes();

            assertEquals(dijkstra.size(), bfs.size(), "length mismatch for " + from + " -> " + to);
            assertEquals(from, bfs.getFirst());
            assertEquals(to, bfs.getLast());
            for (int j = 1; j < bfs.size(); j++) {
                assertTrue(map.areAdjacent(bfs.get(j - 1), bfs.get(j)), "non-adjacent nodes in route");
            }
        }
    }

    private static List<Step<Integer>> steps(CityMap map, int node) {
        List<Step<Integer>> steps = new ArrayList<>();
        for (int next : map.neighbors(node)) {
            steps.add(new Step<>(next, 1));
        }
        return steps;
    }
}
