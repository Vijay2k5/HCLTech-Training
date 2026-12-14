package com.hcl.parking.strategy;

import com.hcl.parking.model.ParkingSlot;
import com.hcl.parking.model.TimeWindow;
import com.hcl.parking.util.ParkingConstants;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

public class HourlyPricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal calculateEstimatedFee(ParkingSlot slot, TimeWindow window) {
        long minutes = window.durationInMinutes();
        long billableHours = Math.max(1, (long) Math.ceil(minutes / 60.0));
        return slot.getEffectiveHourlyRate()
                .multiply(BigDecimal.valueOf(billableHours))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateFinalFee(ParkingSlot slot, TimeWindow bookedWindow, LocalDateTime actualExit) {
        BigDecimal baseFee = calculateEstimatedFee(slot, bookedWindow);

        long overstayMinutes = Duration.between(bookedWindow.end(), actualExit).toMinutes();
        if (overstayMinutes <= ParkingConstants.GRACE_PERIOD_MINUTES) {
            return baseFee;
        }

        long overstayHours = (long) Math.ceil(overstayMinutes / 60.0);
        BigDecimal penaltyRate = slot.getEffectiveHourlyRate().multiply(ParkingConstants.OVERSTAY_MULTIPLIER);
        BigDecimal overstayFee = penaltyRate.multiply(BigDecimal.valueOf(overstayHours));

        return baseFee.add(overstayFee).setScale(2, RoundingMode.HALF_UP);
    }
}