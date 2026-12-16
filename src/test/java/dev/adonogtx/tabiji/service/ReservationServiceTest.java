package dev.adonogtx.tabiji.service;

import dev.adonogtx.tabiji.commons.ScheduledTripUtils;
import dev.adonogtx.tabiji.domain.Seat;
import dev.adonogtx.tabiji.repository.InMemoryReservationRepository;
import dev.adonogtx.tabiji.repository.InMemoryScheduledTripRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {
    private static final Instant NOW = Instant.parse("2026-12-16T12:00:00Z");

    @Mock
    private InMemoryScheduledTripRepository scheduledTripRepository;
    @Mock
    private InMemoryReservationRepository reservationRepository;
    private ReservationService service;
    private ScheduledTripUtils scheduledTripUtils = new ScheduledTripUtils();


    @BeforeEach
    void setUp() {
        var clock = Clock.fixed(NOW, ZoneOffset.UTC);
        service = new ReservationService(scheduledTripRepository, reservationRepository, clock);
    }

    @Test
    @DisplayName("Create reservation returns an active reservation when the seat is available")
    void createReservation_ReturnsActiveReservation_WhenSeatIsAvailable() {
        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(1).seatCode("8A").build();
        trip.addSeat(seat);

        BDDMockito.given(scheduledTripRepository.findById(1L))
                .willReturn(Optional.of(trip));
        BDDMockito.given(reservationRepository.existsActiveByTripAndSeat(trip, seat))
                .willReturn(false);
        BDDMockito.given(reservationRepository.nextId())
                .willReturn(10L);

        var result = service.createReservation(1L, 1, "8A", "Gustavo");

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getSeat()).isEqualTo(seat);
        assertThat(result.getTrip()).isEqualTo(trip);
        assertThat(result.getPassengerName()).isEqualTo("Gustavo");
        assertThat(result.getCreatedAt()).isEqualTo(NOW);
        assertThat(result.isActive()).isTrue();

        BDDMockito.then(reservationRepository).should().save(result);
    }

}