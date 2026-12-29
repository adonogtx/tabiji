package dev.adonogtx.tabiji.controller;

import dev.adonogtx.tabiji.controller.dto.ReservationRequest;
import dev.adonogtx.tabiji.controller.dto.ReservationResponse;
import dev.adonogtx.tabiji.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationService service;

    @PostMapping("/trips/{tripId}/reservations")
    public ResponseEntity<ReservationResponse> reserve(@PathVariable Long tripId,
                                                       @RequestBody ReservationRequest request) {

        var reservation = service.createReservation(tripId,
                request.carNumber(),
                request.seatCode(),
                request.passengerName());

        var reservationResponse = ReservationResponse.from(reservation);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/v1/reservations/{id}")
                .buildAndExpand(reservation.getId())
                .toUri();

        return ResponseEntity.created(location).body(reservationResponse);
    }

    @DeleteMapping("/reservations/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {

        service.cancelReservation(id);

        return ResponseEntity.noContent().build();
    }
}
