package com.hcl.parking.lot.controller;

import com.hcl.parking.lot.dto.ParkingDtos.*;
import com.hcl.parking.lot.entity.SlotTypeCode;
import com.hcl.parking.lot.service.ParkingLotService;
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

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Parking Lots & Slots", description = "Lot configuration, Slot Factory creation, Rate Cards, and Live Availability")
public class ParkingLotController {
    private final ParkingLotService parkingLotService;

    public ParkingLotController(ParkingLotService parkingLotService) {
        this.parkingLotService = parkingLotService;
    }

    @PostMapping("/lots")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Create a new parking lot")
    public ResponseEntity<LotResponse> createLot(Authentication auth, @Valid @RequestBody CreateLotRequest request) {
        Long operatorId = (Long) auth.getPrincipal();
        LotResponse created = parkingLotService.createLot(operatorId, request);
        return ResponseEntity.created(URI.create("/api/v1/lots/" + created.id())).body(created);
    }

    @GetMapping("/lots")
    @Operation(summary = "List active parking lots with pagination and optional city filter")
    public ResponseEntity<Page<LotResponse>> listLots(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ResponseEntity.ok(parkingLotService.listLots(city, PageRequest.of(page, safeSize)));
    }

    @PostMapping("/lots/{lotId}/slots")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Add a parking slot to a lot using SlotFactory")
    public ResponseEntity<SlotResponse> addSlot(@PathVariable Long lotId, @Valid @RequestBody CreateSlotRequest request) {
        SlotResponse created = parkingLotService.addSlot(lotId, request);
        return ResponseEntity.created(URI.create("/api/v1/slots/" + created.id())).body(created);
    }

    @GetMapping("/lots/{lotId}/availability")
    @Operation(summary = "Get live slot map and availability counts for a lot (FR2)")
    public ResponseEntity<LotAvailabilityResponse> getLotAvailability(@PathVariable Long lotId) {
        return ResponseEntity.ok(parkingLotService.getLotAvailability(lotId));
    }

    @GetMapping("/slots/{slotId}")
    @Operation(summary = "Get slot details by ID (used by booking-service via OpenFeign)")
    public ResponseEntity<SlotResponse> getSlot(@PathVariable Long slotId) {
        return ResponseEntity.ok(parkingLotService.getSlotById(slotId));
    }

    @PatchMapping("/slots/{slotId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Update slot physical status (AVAILABLE / OCCUPIED / MAINTENANCE)")
    public ResponseEntity<SlotResponse> updateSlotStatus(
            @PathVariable Long slotId, @Valid @RequestBody UpdateSlotStatusRequest request) {
        return ResponseEntity.ok(parkingLotService.updateSlotStatus(slotId, request.status()));
    }

    @PostMapping("/lots/{lotId}/rates")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Configure rate card for a slot type in a lot")
    public ResponseEntity<RateCardResponse> configureRates(
            @PathVariable Long lotId, @Valid @RequestBody UpsertRateCardRequest request) {
        RateCardResponse created = parkingLotService.configureRateCard(lotId, request);
        return ResponseEntity.created(URI.create("/api/v1/lots/" + lotId + "/rates")).body(created);
    }

    @GetMapping("/lots/{lotId}/rates/{slotType}")
    @Operation(summary = "Fetch active rate card for a lot and slot type")
    public ResponseEntity<RateCardResponse> getActiveRate(
            @PathVariable Long lotId, @PathVariable SlotTypeCode slotType) {
        return ResponseEntity.ok(parkingLotService.getActiveRateCard(lotId, slotType));
    }
}