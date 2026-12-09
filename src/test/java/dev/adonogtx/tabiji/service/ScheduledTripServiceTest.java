package dev.adonogtx.tabiji.service;

import dev.adonogtx.tabiji.commons.ScheduledTripUtils;
import dev.adonogtx.tabiji.domain.DomainException;
import dev.adonogtx.tabiji.domain.Station;
import dev.adonogtx.tabiji.exception.ResourceNotFoundException;
import dev.adonogtx.tabiji.repository.InMemoryScheduledTripRepository;
import dev.adonogtx.tabiji.repository.InMemoryStationRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ScheduledTripServiceTest {

    private static final LocalDate DATE_TO_SEARCH = LocalDate.of(2026, 12, 8);
    private static final String UNKNOWN_ORIGIN_CODE = "ZZZ";
    private static final String UNKNOWN_DESTINATION_CODE = "XXX";
    private static final String ORIGIN_TO_SEARCH = "TYO";
    private static final String DESTINATION_TO_SEARCH = "NAG";
    private static final Station ORIGIN_STATION =
            new Station(ORIGIN_TO_SEARCH, "Tokyo");
    private static final Station DESTINATION_STATION =
            new Station(DESTINATION_TO_SEARCH, "Nagoya");

    @InjectMocks
    private ScheduledTripService service;

    @Mock
    private InMemoryScheduledTripRepository scheduledTripRepository;

    @Mock
    private InMemoryStationRepository stationRepository;

    @Test
    @DisplayName("search throws ResourceNotFoundException when origin is not found")
    void search_ThrowsResourceNotFoundException_WhenOriginIsNotFound() {

        BDDMockito.given(stationRepository.findByCode(UNKNOWN_ORIGIN_CODE))
                .willReturn(Optional.empty());

        Assertions.assertThatException()
                .isThrownBy(() -> service.search(UNKNOWN_ORIGIN_CODE, DESTINATION_TO_SEARCH, DATE_TO_SEARCH))
                .isInstanceOf(ResourceNotFoundException.class)
                .withMessage("The 'origin' station: ZZZ was not found");
    }

    @Test
    @DisplayName("search throws ResourceNotFoundException when destination is not found")
    void search_ThrowsResourceNotFoundException_WhenDestinationIsNotFound() {
        BDDMockito.given(stationRepository.findByCode(ORIGIN_TO_SEARCH))
                .willReturn(Optional.of(ORIGIN_STATION));

        BDDMockito.given(stationRepository.findByCode(UNKNOWN_DESTINATION_CODE))
                .willReturn(Optional.empty());

        Assertions.assertThatException()
                .isThrownBy(() -> service.search(
                        ORIGIN_TO_SEARCH, UNKNOWN_DESTINATION_CODE, DATE_TO_SEARCH))
                .isInstanceOf(ResourceNotFoundException.class)
                .withMessage("The 'destination' station: XXX was not found");
    }

    @Test
    @DisplayName("search throws DomainException when date is null")
    void search_ThrowsDomainException_WhenDateIsNull() {
        Assertions.assertThatException()
                .isThrownBy(() -> service.search(ORIGIN_TO_SEARCH, DESTINATION_TO_SEARCH, null))
                .isInstanceOf(DomainException.class)
                .withMessage("The field 'date' is required");

        BDDMockito.verifyNoInteractions(stationRepository, scheduledTripRepository);
    }

    @Test
    @DisplayName("search returns trip list when there are matching trips")
    void search_ReturnsTripList_WhenThereAreMatchingTrips() {

        var departure = DATE_TO_SEARCH.atTime(9, 0);

        var matchingTrip = new ScheduledTripUtils().newScheduledTripBuilder()
                .origin(ORIGIN_STATION)
                .destination(DESTINATION_STATION)
                .departure(departure)
                .arrival(departure.plusHours(1))
                .build();

        BDDMockito.given(stationRepository.findByCode(ORIGIN_TO_SEARCH))
                .willReturn(Optional.of(ORIGIN_STATION));
        BDDMockito.given(stationRepository.findByCode(DESTINATION_TO_SEARCH))
                .willReturn(Optional.of(DESTINATION_STATION));
        BDDMockito.given(scheduledTripRepository.findByOriginAndDestinationAndDepartureDate(
                        ORIGIN_STATION, DESTINATION_STATION, DATE_TO_SEARCH))
                .willReturn(List.of(matchingTrip));

        var result = service.search(ORIGIN_TO_SEARCH, DESTINATION_TO_SEARCH, DATE_TO_SEARCH);

        Assertions.assertThat(result)
                .containsExactly(matchingTrip);
    }

    @Test
    @DisplayName("search returns empty list when there are no matching trips")
    void search_ReturnsEmptyList_WhenThereAreNoMatchingTrips() {

        BDDMockito.given(stationRepository.findByCode(ORIGIN_TO_SEARCH))
                .willReturn(Optional.of(ORIGIN_STATION));
        BDDMockito.given(stationRepository.findByCode(DESTINATION_TO_SEARCH))
                .willReturn(Optional.of(DESTINATION_STATION));
        BDDMockito.given(scheduledTripRepository.findByOriginAndDestinationAndDepartureDate(
                        ORIGIN_STATION, DESTINATION_STATION, DATE_TO_SEARCH))
                .willReturn(List.of());

        var result = service.search(ORIGIN_TO_SEARCH, DESTINATION_TO_SEARCH, DATE_TO_SEARCH);

        Assertions.assertThat(result)
                .isEmpty();
    }
}
