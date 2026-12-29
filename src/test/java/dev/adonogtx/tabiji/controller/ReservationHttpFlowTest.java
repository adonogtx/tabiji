package dev.adonogtx.tabiji.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReservationHttpFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Reserve returns created when the previous reservation of the seat was cancelled")
    void reserve_ReturnsCreated_WhenPreviousReservationWasCancelled() throws Exception {
        var location = mockMvc.perform(post("/v1/trips/1/reservations")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                    "carNumber": 1,
                                    "seatCode": "8A",
                                    "passengerName": "Hasegawa"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getHeader("Location");

        mockMvc.perform(delete(location))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/v1/trips/1/reservations")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                    "carNumber": 1,
                                    "seatCode": "8A",
                                    "passengerName": "Tanaka"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("ACTIVE")));
    }
}