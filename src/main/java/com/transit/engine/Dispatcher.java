package com.transit.engine;

import com.transit.agent.Customer;
import com.transit.agent.Uber;
import com.transit.model.CityMap;
import com.transit.model.Node;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

/** Attribue les clients aux Uber libres : les paires les plus courtes d'abord (appariement glouton). */
final class Dispatcher {

    private record Pairing(Uber uber, Customer customer, double distance) {
    }

    private final CityMap map;

    Dispatcher(CityMap map) {
        this.map = map;
    }

    /** Thread du moteur seulement, avant la phase parallèle des Uber. */
    void dispatch(List<Uber> ubers, Collection<Customer> open) {
        PriorityQueue<Pairing> queue = new PriorityQueue<>(Comparator.comparingDouble(Pairing::distance));
        for (Uber uber : ubers) {
            if (!uber.isFree()) {
                continue;
            }
            Node here = map.node(uber.currentNode());
            for (Customer customer : open) {
                queue.add(new Pairing(uber, customer, here.distanceTo(map.node(customer.currentRide().from()))));
            }
        }
        Set<Uber> assignedUbers = new HashSet<>();
        Set<Customer> takenCustomers = new HashSet<>();
        while (!queue.isEmpty()) {
            Pairing pairing = queue.poll();
            if (assignedUbers.contains(pairing.uber()) || takenCustomers.contains(pairing.customer())) {
                continue; // paire périmée : l'un des deux est déjà pris
            }
            if (pairing.uber().assign(pairing.customer())) {
                assignedUbers.add(pairing.uber());
                takenCustomers.add(pairing.customer());
            }
        }
    }
}