package com.hcl.parking.lot.dto;

import com.hcl.parking.lot.entity.SlotStatus;
import com.hcl.parking.lot.entity.SlotTypeCode;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class ParkingDtos {
    private ParkingDtos() {}

    public record CreateLotRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Size(max = 255) String address,
            @NotBlank @Size(max = 80) String city,
            @NotNull @Min(1) @Max(5000) Integer totalCapacity
    ) {}

    public record LotResponse(
            Long id,
            Long operatorId,
            String name,
            String address,
            String city,
            Integer totalCapacity,
            boolean active
    ) {}

    public record CreateSlotRequest(
            @NotNull SlotTypeCode slotType,
            @NotBlank @Size(max = 20) String slotCode,
            @NotNull @Min(-3) @Max(20) Integer floorLevel,
            Boolean hasFastCharger
    ) {}

    public record SlotResponse(
            Long id,
            Long lotId,
            SlotTypeCode slotType,
            String slotCode,
            Integer floorLevel,
            boolean hasFastCharger,
            SlotStatus status
    ) {}

    public record UpdateSlotStatusRequest(
            @NotNull SlotStatus status
    ) {}

    public record UpsertRateCardRequest(
            @NotNull SlotTypeCode slotType,
            @NotNull @DecimalMin("0.00") BigDecimal hourlyRate,
            @NotNull @DecimalMin("0.00") BigDecimal flatDailyRate,
            @NotNull @DecimalMin("0.00") BigDecimal monthlyPassRate,
            @NotNull @DecimalMin("0.00") BigDecimal overstayHourlyPenalty
    ) {}

    public record RateCardResponse(
            Long id,
            Long lotId,
            SlotTypeCode slotType,
            BigDecimal hourlyRate,
            BigDecimal flatDailyRate,
            BigDecimal monthlyPassRate,
            BigDecimal overstayHourlyPenalty,
            Instant effectiveFrom
    ) {}

    public record LotAvailabilityResponse(
            Long lotId,
            String lotName,
            String city,
            long totalConfiguredSlots,
            long availableCount,
            List<SlotResponse> slots
    ) {}
}