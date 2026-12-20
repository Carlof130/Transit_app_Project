package com.transit.engine;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Journal des événements de la simulation (modèle producteurs-consommateur).
 *
 * <p>Plusieurs threads (les clients) publient des événements en parallèle dans une file thread-safe
 * ({@link ConcurrentLinkedQueue}). À la fin du tick, le thread unique du moteur vide cette file et
 * conserve les {@value #MAX_HISTORY} événements les plus récents dans une {@link ArrayDeque}.
 */
public final class EventLog {

    public static final int MAX_HISTORY = 10;

    public record Event(long tick, String text) {
    }

    private final ConcurrentLinkedQueue<Event> incoming = new ConcurrentLinkedQueue<>();
    private final Deque<Event> recent = new ArrayDeque<>(MAX_HISTORY);

    /** Publie un événement depuis n'importe quel thread (non bloquant). */
    public void publish(long tick, String text) {
        incoming.offer(new Event(tick, text));
    }

    /**
     * Vide la file d'entrée et met à jour les 10 derniers événements.
     * Appelé uniquement par le thread du moteur pendant la phase de bilan.
     */
    public void drain() {
        Event event;
        while ((event = incoming.poll()) != null) {
            recent.addFirst(event);
            if (recent.size() > MAX_HISTORY) {
                recent.removeLast();
            }
        }
    }

    /** Retourne une copie immuable des derniers événements (le plus récent en premier). */
    public List<Event> latest() {
        return List.copyOf(recent);
    }
}
