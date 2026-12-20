package com.transit.trip;

import com.transit.model.CityMap;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Rouler sur le réseau routier (les Uber). Chaque tronçon coûte une minute simulée.
 */
public final class Roads {

    private static final int UNVISITED = -1;

    private Roads() {
    }

    // FAIT Q14 (★★★) : trouver la route par un parcours en largeur (BFS) au lieu de Dijkstra — voir docs/QUESTIONS.md
    /** @return les nœuds de {@code from} à {@code to}, les deux inclus (le réseau est connexe) */
    public static List<Integer> fastestRoute(CityMap map, int from, int to) {
        return bfsRoute(map, from, to);
    }

    /**
     * Trouve un plus court chemin en nombre de tronçons par parcours en largeur (BFS).
     *
     * @return la liste ordonnée des nœuds de {@code from} à {@code to} (les deux inclus)
     */
    public static List<Integer> bfsRoute(CityMap map, int from, int to) {
        if (from == to) {
            return List.of(from);
        }
        int[] previous = new int[map.nodeCount()];
        Arrays.fill(previous, UNVISITED);
        previous[from] = from;

        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.addLast(from);

        while (!queue.isEmpty()) {
            int current = queue.pollFirst();
            for (int neighbor : map.neighbors(current)) {
                if (previous[neighbor] != UNVISITED) {
                    continue;
                }
                previous[neighbor] = current;
                if (neighbor == to) {
                    return reconstructRoute(previous, from, to);
                }
                queue.addLast(neighbor);
            }
        }
        throw new IllegalStateException("No route from " + from + " to " + to);
    }

    /** Remonte les prédécesseurs depuis {@code to} jusqu'à {@code from} puis inverse le chemin. */
    private static List<Integer> reconstructRoute(int[] previous, int from, int to) {
        List<Integer> route = new ArrayList<>();
        for (int node = to; node != from; node = previous[node]) {
            route.add(node);
        }
        route.add(from);
        Collections.reverse(route);
        return List.copyOf(route);
    }
}
