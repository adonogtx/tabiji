package dev.adonogtx.tabiji.controller.dto;

public record ReservationRequest(int carNumber,
                                 String seatCode,
                                 String passengerName) {
}
