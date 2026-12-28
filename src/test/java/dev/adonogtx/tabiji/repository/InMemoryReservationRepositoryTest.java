
package dev.adonogtx.tabiji.repository;

import dev.adonogtx.tabiji.commons.ReservationUtils;
import dev.adonogtx.tabiji.domain.ReservationStatus;
import dev.adonogtx.tabiji.exception.ResourceNotFoundException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class InMemoryReservationRepositoryTest {

    InMemoryReservationRepository repository = new InMemoryReservationRepository();
    ReservationUtils reservationUtils = new ReservationUtils();

    @Test
    @DisplayName("NextId returns different ids when called twice")
    void nextId_ReturnsDifferentIds_WhenCalledTwice() {
        Long firstId = repository.nextId();
        Long secondId = repository.nextId();

        assertThat(firstId).isEqualTo(1L);
        assertThat(secondId).isEqualTo(2L);
    }

    @Test
    @DisplayName("ExistsActiveByTripAndSeat returns true when an active reservation exists for the seat on the trip")
    void existsActiveByTripAndSeat_ReturnsTrue_WhenActiveReservationExistsForSeatOnTrip() {
        var reservation = reservationUtils.newReservation();
        repository.save(reservation);

        boolean exists = repository.existsActiveByTripAndSeat(reservation.getTrip(), reservation.getSeat());

        assertThat(exists).isTrue();
    }


    @Test
    @DisplayName("ExistsActiveByTripAndSeat returns false when an active reservation does not exist for the seat on the trip")
    void existsActiveByTripAndSeat_ReturnsFalse_WhenActiveReservationDoesNotExistForSeatOnTrip() {
        var reservation = reservationUtils.newReservation();

        boolean result = repository.existsActiveByTripAndSeat(reservation.getTrip(), reservation.getSeat());

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("ExistsActiveByTripAndSeat returns false when the reservation is cancelled")
    void existsActiveByTripAndSeat_ReturnsFalse_WhenReservationIsCancelled() {
        var reservation = reservationUtils.newReservation();
        reservation.cancel();
        repository.save(reservation);

        boolean result = repository.existsActiveByTripAndSeat(reservation.getTrip(), reservation.getSeat());

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("FindById returns reservation when exists")
    void findById_ReturnsReservation_WhenReservationExists() {
        var reservation = reservationUtils.newReservation();
        repository.save(reservation);
        var result = repository.findById(reservation.getId());
        assertThat(result).contains(reservation);
    }

    @Test
    @DisplayName("FindById returns empty when reservation does not exist")
    void findById_ReturnsEmpty_WhenReservationDoesNotExist() {
        var reservation = reservationUtils.newReservation();
        repository.save(reservation);
        var result = repository.findById(99L);
        assertThat(result).isEmpty();
    }
}
