package dev.adonogtx.tabiji.config;

import dev.adonogtx.tabiji.domain.ScheduledTrip;
import dev.adonogtx.tabiji.domain.Seat;
import dev.adonogtx.tabiji.domain.Station;
import dev.adonogtx.tabiji.repository.InMemoryReservationRepository;
import dev.adonogtx.tabiji.repository.InMemoryScheduledTripRepository;
import dev.adonogtx.tabiji.repository.InMemoryStationRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class InMemoryRepositoryConfig {

    @Bean
    public InMemoryStationRepository stationRepository() {
        var stations = List.of(
                new Station("TYO", "Tokyo"),
                new Station("NAG", "Nagoya"),
                new Station("SOK", "Shin-Osaka")
        );

        return new InMemoryStationRepository(stations);
    }

    @Bean
    public InMemoryScheduledTripRepository tripRepository(InMemoryStationRepository stationRepository) {
        var tokyo = findStation(stationRepository, "TYO");
        var nagoya = findStation(stationRepository, "NAG");
        var osaka = findStation(stationRepository, "SOK");

        var car1Seat8A = new Seat(1, "8A");
        var car1Seat9A = new Seat(1, "9A");
        var car2Seat6E = new Seat(2, "6E");
        var car2Seat7E = new Seat(2, "7E");

        var departureTokyo = LocalDateTime.of(2026, 12, 1, 9, 0);
        var arrivalNagoya = LocalDateTime.of(2026, 12, 1, 10, 35);
        var departureNagoya = LocalDateTime.of(2026, 12, 1, 10, 40);
        var arrivalOsaka = LocalDateTime.of(2026, 12, 1, 11, 30);

        var tokyoToNagoya = new ScheduledTrip(1L, tokyo, nagoya, departureTokyo, arrivalNagoya);
        var nagoyaToOsaka = new ScheduledTrip(2L, nagoya, osaka, departureNagoya, arrivalOsaka);

        tokyoToNagoya.addSeat(car1Seat8A);
        tokyoToNagoya.addSeat(car1Seat9A);
        tokyoToNagoya.addSeat(car2Seat6E);
        tokyoToNagoya.addSeat(car2Seat7E);

        nagoyaToOsaka.addSeat(car1Seat8A);
        nagoyaToOsaka.addSeat(car1Seat9A);
        nagoyaToOsaka.addSeat(car2Seat6E);
        nagoyaToOsaka.addSeat(car2Seat7E);

        var trips = List.of(tokyoToNagoya, nagoyaToOsaka);

        return new InMemoryScheduledTripRepository(trips);
    }

    @Bean
    public InMemoryReservationRepository reservationRepository() {
        return new InMemoryReservationRepository();
    }

    private Station findStation(InMemoryStationRepository repository, String code) {
        return repository
                .findByCode(code)
                .orElseThrow(() -> new IllegalStateException("Station " + code + " not found"));
    }
}
