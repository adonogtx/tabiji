
package dev.adonogtx.tabiji.repository;

import dev.adonogtx.tabiji.domain.Reservation;
import dev.adonogtx.tabiji.domain.ScheduledTrip;
import dev.adonogtx.tabiji.domain.Seat;

import java.util.Map;
import java.util.Optional;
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

    public boolean existsActiveByTripAndSeat(ScheduledTrip trip, Seat seat) {
        return reservations.values()
                .stream()
                .anyMatch(reservation -> reservation.getTrip().equals(trip)
                        && reservation.getSeat().equals(seat)
                        && reservation.isActive());
    }

    public Optional<Reservation> findById(Long id) {
        var result = reservations.get(id);
        return Optional.ofNullable(result);
    }
}
