package dev.adonogtx.tabiji.service;

import dev.adonogtx.tabiji.commons.ScheduledTripUtils;
import dev.adonogtx.tabiji.domain.ReservationStatus;
import dev.adonogtx.tabiji.domain.Seat;
import dev.adonogtx.tabiji.repository.InMemoryReservationRepository;
import dev.adonogtx.tabiji.repository.InMemoryScheduledTripRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReservationFlowTest {

    private static final Instant NOW = Instant.parse("2026-12-16T12:00:00Z");

    @Test
    @DisplayName("Create reservation returns an active reservation when the previous reservation was cancelled")
    void createReservation_ReturnsActiveReservation_WhenPreviousReservationWasCancelled() {
        var trip = new ScheduledTripUtils().newScheduledTrip();
        var seat = Seat.builder()
                .carNumber(1)
                .seatCode("8A")
                .build();

        trip.addSeat(seat);
        var scheduledTripRepository = new InMemoryScheduledTripRepository(List.of(trip));
        var reservationRepository = new InMemoryReservationRepository();
        var clock = Clock.fixed(NOW, ZoneOffset.UTC);

        var service = new ReservationService(scheduledTripRepository, reservationRepository, clock);

        var firstReservation = service.createReservation(1L, 1, "8A", "Gustavo");

        service.cancelReservation(firstReservation.getId());

        var secondReservation = service.createReservation(1L, 1, "8A", "Ana");

        assertThat(firstReservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(secondReservation.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
        assertThat(secondReservation.getSeat()).isEqualTo(firstReservation.getSeat());
        assertThat(secondReservation.getTrip()).isEqualTo(firstReservation.getTrip());
        assertThat(secondReservation.getId()).isNotEqualTo(firstReservation.getId());
    }
}
