package dev.adonogtx.tabiji.domain;

public class ReservationAlreadyCancelledException extends DomainException {
    public ReservationAlreadyCancelledException(String message) {
        super(message);
    }
}
