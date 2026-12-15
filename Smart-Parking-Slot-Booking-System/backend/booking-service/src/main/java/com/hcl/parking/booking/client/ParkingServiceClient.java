package com.hcl.parking.booking.client;

import com.hcl.parking.booking.dto.BookingDtos.RemoteRateCardDto;
import com.hcl.parking.booking.dto.BookingDtos.RemoteSlotDto;
import com.hcl.parking.booking.dto.BookingDtos.SlotStatusPatchRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
        name = "parking-service",
        url = "${app.services.parking-url}",
        fallback = ParkingServiceFallback.class
)
public interface ParkingServiceClient {

    @GetMapping("/api/v1/slots/{slotId}")
    RemoteSlotDto getSlot(@PathVariable("slotId") Long slotId);

    @GetMapping("/api/v1/lots/{lotId}/rates/{slotType}")
    RemoteRateCardDto getActiveRate(@PathVariable("lotId") Long lotId, @PathVariable("slotType") String slotType);

    @PatchMapping("/api/v1/slots/{slotId}/status")
    RemoteSlotDto updateSlotStatus(
            @RequestHeader("Authorization") String bearerToken,
            @PathVariable("slotId") Long slotId,
            @RequestBody SlotStatusPatchRequest request
    );
}