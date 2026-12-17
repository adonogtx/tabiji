package dev.adonogtx.tabiji.controller.dto;

import dev.adonogtx.tabiji.domain.Reservation;
import dev.adonogtx.tabiji.domain.ReservationStatus;

public record ReservationResponse(Long id,
                                  Long tripId,
                                  int carNumber,
                                  String seatCode,
                                  String passengerName,
                                  ReservationStatus status) {

    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getTrip().getId(),
                reservation.getSeat().getCarNumber(),
                reservation.getSeat().getSeatCode(),
                reservation.getPassengerName(),
                reservation.getStatus());
    }
}


