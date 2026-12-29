package dev.adonogtx.tabiji.controller.advice;

import dev.adonogtx.tabiji.domain.ReservationAlreadyCancelledException;
import dev.adonogtx.tabiji.exception.ResourceNotFoundException;
import dev.adonogtx.tabiji.exception.SeatAlreadyReservedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SeatAlreadyReservedException.class)
    public ProblemDetail handleSeatAlreadyReserved(SeatAlreadyReservedException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(ResourceNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ReservationAlreadyCancelledException.class)
    public ProblemDetail handleReservationAlreadyCancelled(ReservationAlreadyCancelledException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }
}
