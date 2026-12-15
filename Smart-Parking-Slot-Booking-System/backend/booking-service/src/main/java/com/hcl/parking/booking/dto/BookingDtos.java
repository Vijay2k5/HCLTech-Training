package com.hcl.parking.booking.dto;

import com.hcl.parking.booking.entity.BookingStatus;
import com.hcl.parking.booking.entity.PassStatus;
import com.hcl.parking.booking.entity.PaymentMethod;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

public final class BookingDtos {
    private BookingDtos() {}

    // Concept Hook: Java 21 Record TimeWindow
    public record TimeWindow(Instant start, Instant end) {
        public TimeWindow {
            if (start == null || end == null || !end.isAfter(start)) {
                throw new IllegalArgumentException("End time must be strictly after start time.");
            }
        }
        public long durationMinutes() {
            return Duration.between(start, end).toMinutes();
        }
    }

    // External DTOs mirrored from parking-service via OpenFeign
    public record RemoteSlotDto(
            Long id,
            Long lotId,
            String slotType,
            String slotCode,
            Integer floorLevel,
            boolean hasFastCharger,
            String status
    ) {}

    public record RemoteRateCardDto(
            Long id,
            Long lotId,
            String slotType,
            BigDecimal hourlyRate,
            BigDecimal flatDailyRate,
            BigDecimal monthlyPassRate,
            BigDecimal overstayHourlyPenalty
    ) {}

    public record SlotStatusPatchRequest(String status) {}

    // Booking Requests & Responses
    public record CreateBookingRequest(
            @NotNull Long lotId,
            @NotNull Long slotId,
            @NotBlank
            @Pattern(regexp = "^[A-Z]{2}[0-9]{2}[A-Z]{1,2}[0-9]{4}$",
                     message = "Invalid Indian vehicle plate format (e.g., TN67AB1234)")
            String vehiclePlate,
            @Pattern(regexp = "^(HOURLY|FLAT)$", message = "Pricing mode must be HOURLY or FLAT")
            String pricingMode,
            @NotNull @Future Instant startTime,
            @NotNull @Future Instant endTime
    ) {}

    public record BookingResponse(
            Long id,
            String bookingRef,
            Long driverId,
            Long lotId,
            Long slotId,
            String slotTypeCode,
            String vehiclePlate,
            String pricingMode,
            Instant startTime,
            Instant endTime,
            BigDecimal estimatedAmount,
            BookingStatus status
    ) {}

    // Gate Entry & Exit
    public record GateEntryRequest(
            String bookingRef, // Optional: null/blank for walk-in entry
            @NotNull Long lotId,
            @NotNull Long slotId,
            @NotBlank
            @Pattern(regexp = "^[A-Z]{2}[0-9]{2}[A-Z]{1,2}[0-9]{4}$",
                     message = "Invalid vehicle plate format")
            String vehiclePlate
    ) {}

    public record GateExitRequest(
            @NotBlank String vehiclePlate,
            @NotNull PaymentMethod paymentMethod
    ) {}

    public record EntryExitResponse(
            Long id,
            String bookingRef,
            Long lotId,
            Long slotId,
            String vehiclePlate,
            Instant entryTime,
            Instant exitTime,
            int overstayMinutes,
            BigDecimal totalFee,
            String receiptSummary
    ) {}

    // Monthly Passes
    public record PurchasePassRequest(
            @NotNull Long lotId,
            @NotBlank
            @Pattern(regexp = "^[A-Z]{2}[0-9]{2}[A-Z]{1,2}[0-9]{4}$",
                     message = "Invalid vehicle plate format")
            String vehiclePlate,
            @NotBlank @Pattern(regexp = "^(CAR|BIKE|EV)$") String slotTypeCode,
            @NotNull PaymentMethod paymentMethod
    ) {}

    public record PassResponse(
            Long id,
            Long driverId,
            Long lotId,
            String vehiclePlate,
            String slotTypeCode,
            Instant validFrom,
            Instant validUntil,
            BigDecimal amountPaid,
            PassStatus status
    ) {}

    // Hourly Occupancy Analytics (FR8)
    public record HourlyOccupancyPoint(
            int hourOfDayUtc,
            long arrivalsCount,
            BigDecimal revenueGenerated
    ) {}

    public record LotAnalyticsResponse(
            Long lotId,
            long totalSessions,
            BigDecimal totalRevenue,
            List<HourlyOccupancyPoint> hourlyBreakdown
    ) {}
}