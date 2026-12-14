
package dev.adonogtx.tabiji.repository;

import dev.adonogtx.tabiji.domain.Reservation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryReservationRepository {

    private final Map<Long, Reservation> reservations = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong();

    public void save(Reservation reservation) {
        reservations.put(reservation.getId(), reservation);
    }

    public Long nextId() {
        return counter.incrementAndGet();
    }
}
