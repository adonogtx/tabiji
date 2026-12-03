package dev.adonogtx.tabiji.repository;

import dev.adonogtx.tabiji.domain.ScheduledTrip;
import dev.adonogtx.tabiji.domain.Station;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryScheduledTripRepository {
    private final Map<Long, ScheduledTrip> trips = new HashMap<>();

    public InMemoryScheduledTripRepository(Collection<ScheduledTrip> initialScheduledTrips) {
        for (ScheduledTrip trip : initialScheduledTrips) {
            ScheduledTrip previous = trips.put(trip.getId(), trip);
            if (previous != null) {
                throw new IllegalArgumentException("Duplicate trip id: " + trip.getId());
            }
        }
    }

    public Optional<ScheduledTrip> findById(Long id) {
        var result = trips.get(id);
        return Optional.ofNullable(result);
    }

    public List<ScheduledTrip> findByOriginAndDestinationAndDepartureDate(Station origin,
                                                                          Station destination,
                                                                          LocalDate date) {
        return trips.values().stream()
                .filter(trip -> trip.getOrigin().equals(origin))
                .filter(trip -> trip.getDestination().equals(destination))
                .filter(trip -> trip.getDeparture().toLocalDate().equals(date))
                .sorted(Comparator.comparing(ScheduledTrip::getDeparture))
                .toList();
    }
}
