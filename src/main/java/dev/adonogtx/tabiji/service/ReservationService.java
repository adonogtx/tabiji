package dev.adonogtx.tabiji.service;

import dev.adonogtx.tabiji.domain.Reservation;
import dev.adonogtx.tabiji.exception.ResourceNotFoundException;
import dev.adonogtx.tabiji.exception.SeatAlreadyReservedException;
import dev.adonogtx.tabiji.repository.InMemoryReservationRepository;
import dev.adonogtx.tabiji.repository.InMemoryScheduledTripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private final InMemoryScheduledTripRepository scheduledTripRepository;
    private final InMemoryReservationRepository reservationRepository;
    private final Clock clock;

    public Reservation createReservation(Long tripId, int carNumber, String seatCode, String passengerName) {

        var scheduledTrip = scheduledTripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("The trip %d was not found".formatted(tripId)));

        var seat = scheduledTrip.findSeat(carNumber, seatCode)
                .orElseThrow(() -> new ResourceNotFoundException("The seat %s in car %d was not found on trip %d"
                        .formatted(seatCode, carNumber, tripId)));

        if (reservationRepository.existsActiveByTripAndSeat(scheduledTrip, seat)) {
            var message = "The seat %s in car %d on trip %d is already reserved"
                    .formatted(seat.getSeatCode(), carNumber, tripId);
            throw new SeatAlreadyReservedException(message);
        }

        var reservation = Reservation.builder()
                .id(reservationRepository.nextId())
                .trip(scheduledTrip)
                .seat(seat)
                .passengerName(passengerName)
                .createdAt(clock.instant())
                .build();

        reservationRepository.save(reservation);

        return reservation;
    }

    public void cancelReservation(Long id) {
        var reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("The reservation %d was not found".formatted(id)));
        reservation.cancel();
        reservationRepository.save(reservation);
    }
}
