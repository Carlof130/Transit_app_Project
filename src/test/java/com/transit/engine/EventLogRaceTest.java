package com.transit.engine;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EventLogRaceTest {

    private static final int THREADS = 8;
    private static final int EVENTS_PER_THREAD = 10_000;

    @Test
    void concurrentPublishersNeverCorruptTheLog() throws Exception {
        EventLog log = new EventLog();
        CountDownLatch startGate = new CountDownLatch(1);

        try (ExecutorService pool = Executors.newFixedThreadPool(THREADS)) {
            for (int t = 0; t < THREADS; t++) {
                final int threadId = t;
                pool.submit(() -> {
                    startGate.await();
                    for (int i = 0; i < EVENTS_PER_THREAD; i++) {
                        log.publish(i, "Thread " + threadId + " event " + i);
                    }
                    return null;
                });
            }
            startGate.countDown();
        }

        log.drain();
        assertEquals(EventLog.MAX_HISTORY, log.latest().size());
    }
}
