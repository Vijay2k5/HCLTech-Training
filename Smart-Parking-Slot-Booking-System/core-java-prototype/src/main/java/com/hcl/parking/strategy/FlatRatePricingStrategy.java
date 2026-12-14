package com.hcl.parking.strategy;

import com.hcl.parking.model.ParkingSlot;
import com.hcl.parking.model.TimeWindow;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class FlatRatePricingStrategy implements PricingStrategy {
    private static final BigDecimal FLAT_HOURS_EQUIVALENT = new BigDecimal("8");

    @Override
    public BigDecimal calculateEstimatedFee(ParkingSlot slot, TimeWindow window) {
        return slot.getEffectiveHourlyRate()
                .multiply(FLAT_HOURS_EQUIVALENT)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateFinalFee(ParkingSlot slot, TimeWindow bookedWindow, LocalDateTime actualExit) {
        return calculateEstimatedFee(slot, bookedWindow);
    }
}