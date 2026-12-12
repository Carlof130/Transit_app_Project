package com.transit.agent;

import com.transit.trip.UberRide;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

public final class UberRequests {

    private List<Customer> open = List.of();
    private Deque<Customer> fifoQueue = new ArrayDeque<>();

    // FAIT Q6 (★★) : stratégie « premier arrivé, premier servi » avec une file (ArrayDeque) — voir docs/QUESTIONS.md
    public void refresh(List<Customer> customers) {
        List<Customer> requests = new ArrayList<>();
        for (Customer c : customers) {
            if (c.state() == Customer.State.WAITING && c.currentRide() instanceof UberRide) {
                requests.add(c);
            }
        }
        open = requests;

        List<Customer> ordered = new ArrayList<>(requests);
        ordered.sort(Comparator.comparingLong(Customer::waitingSince));
        Deque<Customer> queue = new ArrayDeque<>(ordered.size());
        for (Customer c : ordered) {
            queue.addLast(c);
        }
        fifoQueue = queue;
    }

    public List<Customer> open() {
        return open;
    }

    public Deque<Customer> fifoQueue() {
        return fifoQueue;
    }
}
