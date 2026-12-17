package dev.adonogtx.tabiji.controller;

import dev.adonogtx.tabiji.commons.ReservationUtils;
import dev.adonogtx.tabiji.service.ReservationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

        then(service).should()
                .createReservation(1L, 3, "12A", "Hasegawa");
    }
}
