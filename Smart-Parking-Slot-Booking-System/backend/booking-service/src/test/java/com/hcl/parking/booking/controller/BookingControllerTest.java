package com.hcl.parking.booking.controller;

import com.hcl.parking.booking.config.SecurityConfig;
import com.hcl.parking.booking.dto.BookingDtos.BookingResponse;
import com.hcl.parking.booking.entity.BookingStatus;
import com.hcl.parking.booking.security.JwtAuthenticationFilter;
import com.hcl.parking.booking.security.JwtService;
import com.hcl.parking.booking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class BookingControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private BookingService bookingService;
    @MockBean private JwtService jwtService;

    @Test
    void createBooking_Unauthenticated_Returns401() throws Exception {
        mockMvc.perform(post("/api/v1/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createBooking_WrongRoleOperator_Returns403() throws Exception {
        var auth = new UsernamePasswordAuthenticationToken(
                2L, "Bearer tok", List.of(new SimpleGrantedAuthority("ROLE_OPERATOR")));
        Instant start = Instant.now().plus(2, ChronoUnit.HOURS);
        Instant end = start.plus(1, ChronoUnit.HOURS);

        String body = """
                {
                  "lotId": 1,
                  "slotId": 10,
                  "vehiclePlate": "TN67AB1234",
                  "pricingMode": "HOURLY",
                  "startTime": "%s",
                  "endTime": "%s"
                }
                """.formatted(start, end);

        mockMvc.perform(post("/api/v1/bookings")
                        .with(authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void createBooking_ValidDriverRequest_Returns201() throws Exception {
        var auth = new UsernamePasswordAuthenticationToken(
                5L, "Bearer tok", List.of(new SimpleGrantedAuthority("ROLE_DRIVER")));
        Instant start = Instant.now().plus(2, ChronoUnit.HOURS);
        Instant end = start.plus(1, ChronoUnit.HOURS);

        when(bookingService.createBooking(eq(5L), any())).thenReturn(
                new BookingResponse(1L, "BK-12345678", 5L, 1L, 10L, "CAR",
                        "TN67AB1234", "HOURLY", start, end, new BigDecimal("50.00"), BookingStatus.CONFIRMED)
        );

        String body = """
                {
                  "lotId": 1,
                  "slotId": 10,
                  "vehiclePlate": "TN67AB1234",
                  "pricingMode": "HOURLY",
                  "startTime": "%s",
                  "endTime": "%s"
                }
                """.formatted(start, end);

        mockMvc.perform(post("/api/v1/bookings")
                        .with(authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingRef").value("BK-12345678"));
    }
}