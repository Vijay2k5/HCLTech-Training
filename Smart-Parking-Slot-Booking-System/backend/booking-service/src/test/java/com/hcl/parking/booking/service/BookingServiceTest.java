package com.hcl.parking.booking.service;

import com.hcl.parking.booking.client.ParkingServiceClient;
import com.hcl.parking.booking.dto.BookingDtos.*;
import com.hcl.parking.booking.entity.Booking;
import com.hcl.parking.booking.entity.BookingStatus;
import com.hcl.parking.booking.repository.*;
import com.hcl.parking.booking.strategy.FlatDailyPricingStrategy;
import com.hcl.parking.booking.strategy.HourlyPricingStrategy;
import com.hcl.parking.booking.strategy.MonthlyPassPricingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private EntryExitRepository entryExitRepository;
    @Mock private MonthlyPassRepository passRepository;
    @Mock private PaymentRepository paymentRepository;
    @Mock private ParkingServiceClient parkingClient;

    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        bookingService = new BookingService(
                bookingRepository,
                entryExitRepository,
                passRepository,
                paymentRepository,
                parkingClient,
                List.of(new HourlyPricingStrategy(), new FlatDailyPricingStrategy(), new MonthlyPassPricingStrategy())
        );
    }

    @Test
    @DisplayName("Should create booking and compute hourly fee when slot is free")
    void createBooking_Success() {
        Instant start = Instant.now().plus(1, ChronoUnit.HOURS);
        Instant end = start.plus(2, ChronoUnit.HOURS);
        var req = new CreateBookingRequest(1L, 10L, "tn67ab1234", "HOURLY", start, end);

        when(parkingClient.getSlot(10L)).thenReturn(
                new RemoteSlotDto(10L, 1L, "CAR", "C-101", 1, false, "AVAILABLE"));
        when(bookingRepository.findOverlappingBookingsForUpdate(eq(10L), anyList(), eq(start), eq(end)))
                .thenReturn(List.of());
        when(passRepository.findFirstByLotIdAndVehiclePlateIgnoreCaseAndStatusAndValidUntilAfter(
                eq(1L), eq("TN67AB1234"), any(), any())).thenReturn(Optional.empty());
        when(parkingClient.getActiveRate(1L, "CAR")).thenReturn(
                new RemoteRateCardDto(1L, 1L, "CAR", new BigDecimal("50.00"),
                        new BigDecimal("300.00"), new BigDecimal("4000.00"), new BigDecimal("75.00")));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingResponse response = bookingService.createBooking(99L, req);

        ArgumentCaptor<Booking> captor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(captor.capture());

        assertEquals("TN67AB1234", captor.getValue().getVehiclePlate());
        assertEquals(new BigDecimal("100.00"), response.estimatedAmount());
        assertEquals(BookingStatus.CONFIRMED, response.status());
    }

    @Test
    @DisplayName("Should throw IllegalStateException when overlapping booking exists")
    void createBooking_DuplicateOverlap_ThrowsConflict() {
        Instant start = Instant.now().plus(1, ChronoUnit.HOURS);
        Instant end = start.plus(2, ChronoUnit.HOURS);
        var req = new CreateBookingRequest(1L, 10L, "TN67AB1234", "HOURLY", start, end);

        when(parkingClient.getSlot(10L)).thenReturn(
                new RemoteSlotDto(10L, 1L, "CAR", "C-101", 1, false, "AVAILABLE"));
        when(bookingRepository.findOverlappingBookingsForUpdate(eq(10L), anyList(), eq(start), eq(end)))
                .thenReturn(List.of(new Booking()));

        assertThrows(IllegalStateException.class, () -> bookingService.createBooking(99L, req));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should prevent user from cancelling another driver's booking (IDOR check)")
    void cancelBooking_WrongOwner_ThrowsAccessDenied() {
        Booking existing = new Booking();
        existing.setDriverId(100L);
        existing.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(5L)).thenReturn(Optional.of(existing));

        assertThrows(AccessDeniedException.class, () -> bookingService.cancelBooking(200L, 5L));
    }
}