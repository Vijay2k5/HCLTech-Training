package com.hcl.parking.booking.controller;

import com.hcl.parking.booking.dto.BookingDtos.*;
import com.hcl.parking.booking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Bookings, Gate & Passes", description = "Advance Slot Booking, Entry/Exit Gate Billing, Monthly Passes & Analytics")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/bookings")
    @PreAuthorize("hasRole('DRIVER')")
    @Operation(summary = "Book a parking slot for a time window with atomic overlap check (FR3 & FR4)")
    public ResponseEntity<BookingResponse> createBooking(
            Authentication auth, @Valid @RequestBody CreateBookingRequest request) {
        Long driverId = (Long) auth.getPrincipal();
        BookingResponse created = bookingService.createBooking(driverId, request);
        return ResponseEntity.created(URI.create("/api/v1/bookings/" + created.id())).body(created);
    }

    @GetMapping("/bookings/me")
    @PreAuthorize("hasRole('DRIVER')")
    @Operation(summary = "Get paginated booking history for the logged-in driver")
    public ResponseEntity<Page<BookingResponse>> myBookings(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long driverId = (Long) auth.getPrincipal();
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ResponseEntity.ok(bookingService.getMyBookings(driverId, PageRequest.of(page, safeSize)));
    }

    @PatchMapping("/bookings/{id}/cancel")
    @PreAuthorize("hasRole('DRIVER')")
    @Operation(summary = "Cancel a confirmed booking (with IDOR ownership enforcement)")
    public ResponseEntity<BookingResponse> cancelBooking(Authentication auth, @PathVariable Long id) {
        Long driverId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(bookingService.cancelBooking(driverId, id));
    }

    @PostMapping("/entries")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Record vehicle entry at lot gate (FR5)")
    public ResponseEntity<EntryExitResponse> recordEntry(
            Authentication auth, @Valid @RequestBody GateEntryRequest request) {
        Long operatorId = (Long) auth.getPrincipal();
        String bearerToken = (String) auth.getCredentials();
        EntryExitResponse created = bookingService.recordGateEntry(operatorId, bearerToken, request);
        return ResponseEntity.created(URI.create("/api/v1/entries/" + created.id())).body(created);
    }

    @PostMapping("/exits")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Record vehicle exit, compute overstay fee, and generate receipt (FR5 & FR6)")
    public ResponseEntity<EntryExitResponse> recordExit(
            Authentication auth, @Valid @RequestBody GateExitRequest request) {
        String bearerToken = (String) auth.getCredentials();
        return ResponseEntity.ok(bookingService.recordGateExit(bearerToken, request));
    }

    @PostMapping("/passes")
    @PreAuthorize("hasRole('DRIVER')")
    @Operation(summary = "Purchase a 30-day monthly parking pass (FR7)")
    public ResponseEntity<PassResponse> purchasePass(
            Authentication auth, @Valid @RequestBody PurchasePassRequest request) {
        Long driverId = (Long) auth.getPrincipal();
        PassResponse created = bookingService.purchaseMonthlyPass(driverId, request);
        return ResponseEntity.created(URI.create("/api/v1/passes/" + created.id())).body(created);
    }

    @GetMapping("/passes/me")
    @PreAuthorize("hasRole('DRIVER')")
    @Operation(summary = "List monthly passes purchased by the logged-in driver")
    public ResponseEntity<List<PassResponse>> myPasses(Authentication auth) {
        Long driverId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(bookingService.getMyPasses(driverId));
    }

    @GetMapping("/analytics/lots/{lotId}/occupancy")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "View hourly occupancy and revenue analytics for a lot (FR8)")
    public ResponseEntity<LotAnalyticsResponse> getAnalytics(
            @PathVariable Long lotId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        Instant effectiveTo = (to != null) ? to : Instant.now();
        Instant effectiveFrom = (from != null) ? from : effectiveTo.minus(Duration.ofDays(7));
        return ResponseEntity.ok(bookingService.getHourlyOccupancyAnalytics(lotId, effectiveFrom, effectiveTo));
    }
}