package dev.adonogtx.tabiji.service;

import dev.adonogtx.tabiji.commons.ReservationUtils;
import dev.adonogtx.tabiji.commons.ScheduledTripUtils;
import dev.adonogtx.tabiji.domain.Reservation;
import dev.adonogtx.tabiji.domain.ReservationAlreadyCancelledException;
import dev.adonogtx.tabiji.domain.ReservationStatus;
import dev.adonogtx.tabiji.domain.Seat;
import dev.adonogtx.tabiji.exception.ResourceNotFoundException;
import dev.adonogtx.tabiji.exception.SeatAlreadyReservedException;
import dev.adonogtx.tabiji.repository.InMemoryReservationRepository;
import dev.adonogtx.tabiji.repository.InMemoryScheduledTripRepository;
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
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-16T12:00:00Z");

    @Mock
    private InMemoryScheduledTripRepository scheduledTripRepository;

    @Mock
    private InMemoryReservationRepository reservationRepository;

    private ReservationService service;
    private final ScheduledTripUtils scheduledTripUtils = new ScheduledTripUtils();
    private final ReservationUtils reservationUtils = new ReservationUtils();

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

    @Test
    @DisplayName("Create reservation throws ResourceNotFoundException when the trip does not exist")
    void createReservation_ThrowsResourceNotFoundException_WhenTripDoesNotExist() {
        BDDMockito.given(scheduledTripRepository.findById(99L))
                .willReturn(Optional.empty());

        assertThatExceptionOfType(ResourceNotFoundException.class)
                .isThrownBy(() -> service.createReservation(99L, 1, "8A", "Gustavo"))
                .withMessage("The trip 99 was not found");

        BDDMockito.then(reservationRepository).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("Create reservation throws ResourceNotFoundException when the seat does not exist on the trip")
    void createReservation_ThrowsResourceNotFoundException_WhenSeatDoesNotExistOnTrip() {
        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(1).seatCode("8A").build();
        trip.addSeat(seat);

        BDDMockito.given(scheduledTripRepository.findById(1L))
                .willReturn(Optional.of(trip));

        assertThatExceptionOfType(ResourceNotFoundException.class)
                .isThrownBy(() -> service.createReservation(1L, 1, "9A", "Gustavo"))
                .withMessage("The seat 9A in car 1 was not found on trip 1");

        BDDMockito.then(reservationRepository).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("Create reservation throws SeatAlreadyReservedException when the seat has an active reservation")
    void createReservation_ThrowsSeatAlreadyReservedException_WhenSeatHasActiveReservation() {
        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(1).seatCode("8A").build();
        trip.addSeat(seat);

        BDDMockito.given(scheduledTripRepository.findById(1L))
                .willReturn(Optional.of(trip));
        BDDMockito.given(reservationRepository.existsActiveByTripAndSeat(trip, seat))
                .willReturn(true);

        assertThatExceptionOfType(SeatAlreadyReservedException.class)
                .isThrownBy(() -> service.createReservation(1L, 1, "8A", "Gustavo"))
                .withMessage("The seat 8A in car 1 on trip 1 is already reserved");

        BDDMockito.then(reservationRepository).should(never()).save(any());
    }

    @Test
    @DisplayName("Cancel reservation cancels the reservation when it exists")
    void cancelReservation_CancelsReservation_WhenReservationExists() {
        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(1).seatCode("8A").build();
        trip.addSeat(seat);
        var reservation = Reservation.builder()
                .id(1L)
                .trip(trip)
                .seat(seat)
                .passengerName("Gustavo")
                .createdAt(NOW)
                .build();
        BDDMockito.given(reservationRepository.findById(1L)).willReturn(Optional.of(reservation));

        service.cancelReservation(1L);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        BDDMockito.then(reservationRepository).should().save(reservation);
    }

    @Test
    @DisplayName("Cancel reservation throws ResourceNotFoundException when reservation does not exist")
    void cancelReservation_ThrowsResourceNotFoundException_WhenReservationDoesNotExist() {
        BDDMockito.given(reservationRepository.findById(99L)).willReturn(Optional.empty());

        assertThatExceptionOfType(ResourceNotFoundException.class)
                .isThrownBy(() -> service.cancelReservation(99L))
                .withMessage("The reservation 99 was not found");

        BDDMockito.then(reservationRepository).should(never()).save(any());
    }

    @Test
    @DisplayName("Cancel reservation throws ReservationAlreadyCancelledException when reservation is already cancelled")
    void cancelReservation_ThrowsReservationAlreadyCancelledException_WhenReservationIsAlreadyCancelled() {
        var reservation = reservationUtils.newReservation();
        reservation.cancel();
        BDDMockito.given(reservationRepository.findById(1L)).willReturn(Optional.of(reservation));

        assertThatExceptionOfType(ReservationAlreadyCancelledException.class)
                .isThrownBy(() -> service.cancelReservation(1L))
                .withMessage("The reservation 1 cannot be cancelled because its status is CANCELLED");

        BDDMockito.then(reservationRepository).should(never()).save(any());
    }
}
