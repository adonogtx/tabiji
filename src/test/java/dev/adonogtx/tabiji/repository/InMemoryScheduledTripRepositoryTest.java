package dev.adonogtx.tabiji.repository;

import dev.adonogtx.tabiji.commons.ScheduledTripUtils;
import dev.adonogtx.tabiji.domain.ScheduledTrip;
import dev.adonogtx.tabiji.domain.Station;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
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
    @DisplayName("Find by origin, destination and departure date returns matching trips")
    void findByOriginAndDestinationAndDepartureDate_ReturnsTrips_WhenCriteriaMatch() {
        var nagoya = new Station("NAG", "Nagoya");
        var osaka = new Station("OSA", "Osaka");
        var tokyo = new Station("TYO", "Tokyo");

        var departure = LocalDate.of(2026, 11, 16);

        var firstTrip = scheduledTripUtils.newScheduledTripBuilder()
                .id(1L)
                .origin(tokyo)
                .destination(nagoya)
                .build();

        var secondTrip = scheduledTripUtils.newScheduledTripBuilder()
                .id(2L)
                .origin(nagoya)
                .destination(osaka)
                .departure(departure.atTime(9, 0))
                .build();

        var repository = new InMemoryScheduledTripRepository(List.of(firstTrip, secondTrip));

        var result = repository.findByOriginAndDestinationAndDepartureDate(
                nagoya, osaka, departure
        );

        assertThat(result).containsExactly(secondTrip);
    }
}
