package dev.adonogtx.tabiji.controller;

import dev.adonogtx.tabiji.commons.ReservationUtils;
import dev.adonogtx.tabiji.domain.ReservationAlreadyCancelledException;
import dev.adonogtx.tabiji.exception.ResourceNotFoundException;
import dev.adonogtx.tabiji.exception.SeatAlreadyReservedException;
import dev.adonogtx.tabiji.service.ReservationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservationService service;

    private final ReservationUtils reservationUtils = new ReservationUtils();

    @Test
    @DisplayName("Reserve returns the created reservation when the request is valid")
    void reserve_ReturnsCreatedReservation_WhenRequestIsValid() throws Exception {
        var reservation = reservationUtils.newReservation();

        given(service.createReservation(1L, 3, "12A", "Hasegawa"))
                .willReturn(reservation);

        mockMvc.perform(post("/v1/trips/1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "carNumber": 3,
                                    "seatCode": "12A",
                                    "passengerName": "Hasegawa"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        "http://localhost/v1/reservations/1"
                ))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.tripId").value(1))
                .andExpect(jsonPath("$.carNumber").value(3))
                .andExpect(jsonPath("$.seatCode").value("12A"))
                .andExpect(jsonPath("$.passengerName").value("Hasegawa"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        then(service).should().createReservation(1L, 3, "12A", "Hasegawa");
    }

    @Test
    @DisplayName("Reserve returns conflict when seat has an active reservation")
    void reserve_ReturnsConflict_WhenSeatHasActiveReservation() throws Exception {
        var expectedJson = """
                {
                    "title": "Conflict",
                    "status": 409,
                    "detail": "The seat 12A in car 3 on trip 1 is already reserved",
                    "instance": "/v1/trips/1/reservations"
                }
                """;

        given(service.createReservation(1L, 3, "12A", "Hasegawa"))
                .willThrow(new SeatAlreadyReservedException(
                        "The seat 12A in car 3 on trip 1 is already reserved"
                ));

        mockMvc.perform(post("/v1/trips/1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "carNumber": 3,
                                    "seatCode": "12A",
                                    "passengerName": "Hasegawa"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("Reserve returns not found when scheduled trip is unknown")
    void reserve_ReturnsNotFound_WhenScheduledTripIsUnknown() throws Exception {
        var expectedJson = """
                {
                    "title": "Not Found",
                    "status": 404,
                    "detail": "The trip 99 was not found",
                    "instance": "/v1/trips/99/reservations"
                }
                """;

        given(service.createReservation(99L, 3, "12A", "Hasegawa"))
                .willThrow(new ResourceNotFoundException("The trip 99 was not found"));

        mockMvc.perform(post("/v1/trips/99/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "carNumber": 3,
                                    "seatCode": "12A",
                                    "passengerName": "Hasegawa"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("Reserve returns not found when seat is unknown")
    void reserve_ReturnsNotFound_WhenSeatIsUnknown() throws Exception {
        var expectedJson = """
                {
                    "title": "Not Found",
                    "status": 404,
                    "detail": "The seat 99Z in car 3 was not found on trip 1",
                    "instance": "/v1/trips/1/reservations"
                }
                """;

        given(service.createReservation(1L, 3, "99Z", "Hasegawa"))
                .willThrow(new ResourceNotFoundException(
                        "The seat 99Z in car 3 was not found on trip 1"));

        mockMvc.perform(post("/v1/trips/1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "carNumber": 3,
                                    "seatCode": "99Z",
                                    "passengerName": "Hasegawa"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("Cancel returns no content when reservation is cancelled")
    void cancel_ReturnsNoContent_WhenReservationIsCancelled() throws Exception {
        mockMvc.perform(delete("/v1/reservations/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        then(service).should().cancelReservation(1L);
    }

    @Test
    @DisplayName("Cancel returns not found when reservation does not exist")
    void cancel_ReturnsNotFound_WhenReservationDoesNotExist() throws Exception {
        var expectedJson = """
                {
                    "title": "Not Found",
                    "status": 404,
                    "detail": "The reservation 99 was not found",
                    "instance": "/v1/reservations/99"
                }
                """;

        willThrow(new ResourceNotFoundException("The reservation 99 was not found"))
                .given(service).cancelReservation(99L);

        mockMvc.perform(delete("/v1/reservations/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("Cancel returns conflict when reservation is already cancelled")
    void cancel_ReturnsConflict_WhenReservationIsAlreadyCancelled() throws Exception {
        var expectedJson = """
                {
                    "title": "Conflict",
                    "status": 409,
                    "detail": "The reservation 1 cannot be cancelled because its status is CANCELLED",
                    "instance": "/v1/reservations/1"
                }
                """;

        willThrow(new ReservationAlreadyCancelledException(
                "The reservation 1 cannot be cancelled because its status is CANCELLED"))
                .given(service).cancelReservation(1L);

        mockMvc.perform(delete("/v1/reservations/1"))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));
    }
}
