package dev.adonogtx.tabiji.repository;

import dev.adonogtx.tabiji.commons.ScheduledTripUtils;
import dev.adonogtx.tabiji.domain.ScheduledTrip;
import dev.adonogtx.tabiji.domain.Station;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryScheduledTripRepositoryTest {

    private final ScheduledTripUtils scheduledTripUtils = new ScheduledTripUtils();

    @Test
    @DisplayName("Find by id returns the trip when the id exists")
    void findById_ReturnsTrip_WhenIdExists() {
        var tokyo = new Station("TYO", "Tokyo");
        var nagoya = new Station("NAG", "Nagoya");
        var tokyoToNagoya = new ScheduledTrip(
                1L,
                tokyo,
                nagoya,
                LocalDateTime.of(2026, 12, 1, 9, 0),
                LocalDateTime.of(2026, 12, 1, 10, 35)
        );

        var repository = new InMemoryScheduledTripRepository(List.of(
                tokyoToNagoya,
                new ScheduledTrip(
                        2L,
                        nagoya,
                        new Station("SOK", "Shin-Osaka"),
                        LocalDateTime.of(2026, 12, 1, 10, 40),
                        LocalDateTime.of(2026, 12, 1, 11, 30)
                )
        ));

        var result = repository.findById(1L);

        assertThat(result).hasValue(tokyoToNagoya);
    }

    @Test
    @DisplayName("Find by id returns empty when the id does not exist")
    void findById_ReturnsEmpty_WhenIdDoesNotExist() {
        var repository = new InMemoryScheduledTripRepository(List.of(
                scheduledTripUtils.newScheduledTrip()
        ));

        var result = repository.findById(999L);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Constructor throws IllegalArgumentException when ids are duplicated")
    void constructor_ThrowsIllegalArgumentException_WhenIdsAreDuplicated() {
        var firstTrip = scheduledTripUtils.newScheduledTripBuilder()
                .id(1L)
                .build();

        var secondTrip = scheduledTripUtils.newScheduledTripBuilder()
                .id(1L)
                .departure(LocalDateTime.of(2026, 11, 17, 9, 0))
                .arrival(LocalDateTime.of(2026, 11, 17, 10, 0))
                .build();

        assertThatThrownBy(() -> new InMemoryScheduledTripRepository(List.of(
                firstTrip,
                secondTrip)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Duplicate trip id: 1");
    }

    @Test
    @DisplayName("Find by origin, destination and departure date excludes the trip when the origin differs")
    void findByOriginAndDestinationAndDepartureDate_ExcludesTrip_WhenOriginDiffers() {
        var nagoya = new Station("NAG", "Nagoya");
        var osaka = new Station("OSA", "Osaka");
        var tokyo = new Station("TYO", "Tokyo");

        var departure = LocalDateTime.of(2026, 11, 16, 9, 0);
        var departureToSearch = departure.toLocalDate();

        var tokyoToOsaka = scheduledTripUtils.newScheduledTripBuilder()
                .id(1L)
                .origin(tokyo)
                .destination(osaka)
                .departure(departure)
                .build();

        var nagoyaToOsaka = scheduledTripUtils.newScheduledTripBuilder()
                .id(2L)
                .origin(nagoya)
                .destination(osaka)
                .departure(departure)
                .build();

        var repository = new InMemoryScheduledTripRepository(List.of(tokyoToOsaka, nagoyaToOsaka));

        var result = repository.findByOriginAndDestinationAndDepartureDate(
                nagoya, osaka, departureToSearch
        );

        assertThat(result).containsExactly(nagoyaToOsaka);
    }

    @Test
    @DisplayName("Find by origin, destination and departure date excludes the trip when the destination differs")
    void findByOriginAndDestinationAndDepartureDate_ExcludesTrip_WhenDestinationDiffers() {
        var nagoya = new Station("NAG", "Nagoya");
        var osaka = new Station("OSA", "Osaka");
        var tokyo = new Station("TYO", "Tokyo");

        var departure = LocalDateTime.of(2026, 11, 16, 9, 0);
        var departureToSearch = departure.toLocalDate();

        var tokyoToOsaka = scheduledTripUtils.newScheduledTripBuilder()
                .id(1L)
                .origin(tokyo)
                .destination(osaka)
                .departure(departure)
                .build();

        var tokyoToNagoya = scheduledTripUtils.newScheduledTripBuilder()
                .id(2L)
                .origin(tokyo)
                .destination(nagoya)
                .departure(departure)
                .build();

        var repository = new InMemoryScheduledTripRepository(List.of(tokyoToOsaka, tokyoToNagoya));

        var result = repository.findByOriginAndDestinationAndDepartureDate(
                tokyo, nagoya, departureToSearch
        );

        assertThat(result).containsExactly(tokyoToNagoya);
    }

    @Test
    @DisplayName("Find by origin, destination and departure date excludes the trip when the departure date differs")
    void findByOriginAndDestinationAndDepartureDate_ExcludesTrip_WhenDepartureDateDiffers() {
        var nagoya = new Station("NAG", "Nagoya");
        var tokyo = new Station("TYO", "Tokyo");

        var departure = LocalDateTime.of(2026, 11, 16, 9, 0);
        var arrival = LocalDateTime.of(2026, 11, 16, 10, 0);
        var arrivalAnotherDay = arrival.minusDays(1);
        var departureAnotherDay = departure.minusDays(1);
        var departureToSearch = departure.toLocalDate();

        var tokyoToNagoyaOneDayBefore = scheduledTripUtils.newScheduledTripBuilder()
                .id(1L)
                .origin(tokyo)
                .destination(nagoya)
                .departure(departureAnotherDay)
                .arrival(arrivalAnotherDay)
                .build();

        var tokyoToNagoya = scheduledTripUtils.newScheduledTripBuilder()
                .id(2L)
                .origin(tokyo)
                .destination(nagoya)
                .departure(departure)
                .arrival(arrival)
                .build();

        var repository = new InMemoryScheduledTripRepository(List.of(tokyoToNagoyaOneDayBefore, tokyoToNagoya));

        var result = repository.findByOriginAndDestinationAndDepartureDate(
                tokyo, nagoya, departureToSearch
        );

        assertThat(result).containsExactly(tokyoToNagoya);
    }

    @Test
    @DisplayName("Find by origin, destination and departure date returns trip when departures are at midnight boundaries")
    void findByOriginAndDestinationAndDepartureDate_ReturnsTrip_WhenDeparturesAreAtMidnightBoundaries() {
        var nagoya = new Station("NAG", "Nagoya");
        var tokyo = new Station("TYO", "Tokyo");

        var departure = LocalDateTime.of(2026, 11, 16, 0, 0);
        var departureToSearch = departure.toLocalDate();

        var arrival = departure.plusHours(1);
        var departureAnotherDay = departure.minusMinutes(1);

        var tokyoToNagoyaOneDayBefore = scheduledTripUtils.newScheduledTripBuilder()
                .id(1L)
                .origin(tokyo)
                .destination(nagoya)
                .departure(departureAnotherDay)
                .arrival(arrival)
                .build();

        var tokyoToNagoya = scheduledTripUtils.newScheduledTripBuilder()
                .id(2L)
                .origin(tokyo)
                .destination(nagoya)
                .departure(departure)
                .arrival(arrival)
                .build();

        var repository = new InMemoryScheduledTripRepository(
                List.of(tokyoToNagoyaOneDayBefore, tokyoToNagoya)
        );

        var result = repository.findByOriginAndDestinationAndDepartureDate(
                tokyo, nagoya, departureToSearch
        );

        assertThat(result).containsExactly(tokyoToNagoya);
    }

    @Test
    @DisplayName("Find by origin, destination and departure date returns empty list when there are no matching trips")
    void findByOriginAndDestinationAndDepartureDate_ReturnsEmptyList_WhenThereAreNoMatchingTrips() {
        var tokyo = new Station("TYO", "Tokyo");
        var nagoya = new Station("NAG", "Nagoya");

        var departure = LocalDateTime.of(2026, 11, 16, 0, 0);
        var departureAnotherDay = departure.minusDays(1);
        var arrival = departureAnotherDay.plusHours(1);

        var tokyoToNagoya = scheduledTripUtils.newScheduledTripBuilder()
                .id(1L)
                .origin(tokyo)
                .destination(nagoya)
                .departure(departureAnotherDay)
                .arrival(arrival)
                .build();

        var repository = new InMemoryScheduledTripRepository(
                List.of(tokyoToNagoya)
        );

        var result = repository.findByOriginAndDestinationAndDepartureDate(
                tokyo, nagoya, departure.toLocalDate()
        );

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Find by origin, destination and departure date returns a list ordered by departure time when there are matching trips")
    void findByOriginAndDestinationAndDepartureDate_ReturnsOrderedByDepartureTime_WhenThereAreMatchingTrips() {
        var nagoya = new Station("NAG", "Nagoya");
        var tokyo = new Station("TYO", "Tokyo");

        var morningDeparture = LocalDateTime.of(2026, 11, 16, 9, 0);
        var afternoonDeparture = morningDeparture.plusHours(6);
        var nightDeparture = afternoonDeparture.plusHours(6);
        var departureToSearch = morningDeparture.toLocalDate();

        var morningArrival = morningDeparture.plusHours(1);
        var afternoonArrival = afternoonDeparture.plusHours(1);
        var nightArrival = nightDeparture.plusHours(1);

        var tokyoMorning = scheduledTripUtils.newScheduledTripBuilder()
                .id(3L)
                .origin(tokyo)
                .destination(nagoya)
                .departure(morningDeparture)
                .arrival(morningArrival)
                .build();

        var tokyoAfternoon = scheduledTripUtils.newScheduledTripBuilder()
                .id(1L)
                .origin(tokyo)
                .destination(nagoya)
                .departure(afternoonDeparture)
                .arrival(afternoonArrival)
                .build();

        var tokyoNight = scheduledTripUtils.newScheduledTripBuilder()
                .id(2L)
                .origin(tokyo)
                .destination(nagoya)
                .departure(nightDeparture)
                .arrival(nightArrival)
                .build();

        var repository = new InMemoryScheduledTripRepository(
                List.of(tokyoAfternoon, tokyoMorning, tokyoNight)
        );

        var result = repository.findByOriginAndDestinationAndDepartureDate(
                tokyo, nagoya, departureToSearch
        );

        assertThat(result).containsExactly(tokyoMorning, tokyoAfternoon, tokyoNight);
    }
}
