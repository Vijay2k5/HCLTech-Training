package com.hcl.parking.booking.client;

import com.hcl.parking.booking.dto.BookingDtos.RemoteRateCardDto;
import com.hcl.parking.booking.dto.BookingDtos.RemoteSlotDto;
import com.hcl.parking.booking.dto.BookingDtos.SlotStatusPatchRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ParkingServiceFallback implements ParkingServiceClient {
    private static final Logger log = LoggerFactory.getLogger(ParkingServiceFallback.class);

    @Override
    public RemoteSlotDto getSlot(Long slotId) {
        log.error("Fallback triggered: parking-service unavailable when fetching slotId={}", slotId);
        throw new IllegalStateException("Parking inventory service is temporarily unavailable. Please retry.");
    }

    @Override
    public RemoteRateCardDto getActiveRate(Long lotId, String slotType) {
        log.error("Fallback triggered: parking-service unavailable for lotId={} slotType={}", lotId, slotType);
        throw new IllegalStateException("Parking rate service is temporarily unavailable. Please retry.");
    }

    @Override
    public RemoteSlotDto updateSlotStatus(String bearerToken, Long slotId, SlotStatusPatchRequest request) {
        log.warn("Fallback triggered: could not sync physical status for slotId={}", slotId);
        return null;
    }
}