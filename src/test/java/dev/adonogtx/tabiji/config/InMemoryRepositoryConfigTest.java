package dev.adonogtx.tabiji.config;

import dev.adonogtx.tabiji.domain.ScheduledTrip;
import dev.adonogtx.tabiji.domain.Seat;
import dev.adonogtx.tabiji.repository.InMemoryScheduledTripRepository;
import dev.adonogtx.tabiji.repository.InMemoryStationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryRepositoryConfigTest {

    private final InMemoryRepositoryConfig config = new InMemoryRepositoryConfig();

    @Test
    @DisplayName("Station repository contains the initial stations")
    void stationRepository_ContainsInitialStations() {
        InMemoryStationRepository repository = config.stationRepository();

        assertThat(repository.findByCode("TYO"))
                .hasValueSatisfying(station ->
                        assertThat(station.getName()).isEqualTo("Tokyo"));

        assertThat(repository.findByCode("NAG"))
                .hasValueSatisfying(station ->
                        assertThat(station.getName()).isEqualTo("Nagoya"));

        assertThat(repository.findByCode("SOK"))
                .hasValueSatisfying(station ->
                        assertThat(station.getName()).isEqualTo("Shin-Osaka"));
    }

    @Test
    @DisplayName("Trip repository contains the initial trips")
    void tripRepository_ContainsInitialTrips() {
        InMemoryStationRepository stationRepository = config.stationRepository();
        InMemoryScheduledTripRepository tripRepository =
                config.tripRepository(stationRepository);

        assertThat(tripRepository.findById(1L))
                .hasValueSatisfying(trip -> {
                    assertThat(trip.getOrigin().getCode()).isEqualTo("TYO");
                    assertThat(trip.getDestination().getCode()).isEqualTo("NAG");
                });

        assertThat(tripRepository.findById(2L))
                .hasValueSatisfying(trip -> {
                    assertThat(trip.getOrigin().getCode()).isEqualTo("NAG");
                    assertThat(trip.getDestination().getCode()).isEqualTo("SOK");
                });
    }

    @Test
    @DisplayName("Trip repository provides seats in at least two cars per trip")
    void tripRepository_ProvidesSeatsInAtLeastTwoCarsPerTrip() {
        InMemoryStationRepository stationRepository = config.stationRepository();
        InMemoryScheduledTripRepository tripRepository =
                config.tripRepository(stationRepository);

        ScheduledTrip firstTrip = tripRepository.findById(1L).orElseThrow();
        ScheduledTrip secondTrip = tripRepository.findById(2L).orElseThrow();

        assertThat(countDistinctCars(firstTrip)).isGreaterThanOrEqualTo(2);
        assertThat(countDistinctCars(secondTrip)).isGreaterThanOrEqualTo(2);
    }

    private long countDistinctCars(ScheduledTrip trip) {
        return trip.getSeats().stream()
                .map(Seat::getCarNumber)
                .distinct()
                .count();
    }
}
