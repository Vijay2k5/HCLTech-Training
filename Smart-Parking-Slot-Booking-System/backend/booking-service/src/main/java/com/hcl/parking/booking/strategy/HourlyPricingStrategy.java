package com.hcl.parking.booking.strategy;

import com.hcl.parking.booking.dto.BookingDtos.RemoteRateCardDto;
import com.hcl.parking.booking.dto.BookingDtos.TimeWindow;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;

@Component
public class HourlyPricingStrategy implements PricingStrategy {
    private static final int GRACE_MINUTES = 15;

    @Override
    public String mode() {
        return "HOURLY";
    }

    @Override
    public BigDecimal calculateBookingFee(RemoteRateCardDto rate, TimeWindow window) {
        long hours = Math.max(1, (long) Math.ceil(window.durationMinutes() / 60.0));
        return rate.hourlyRate().multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateFinalExitFee(
            RemoteRateCardDto rate, Instant entryTime, Instant scheduledEnd, Instant actualExit) {
        Instant effectiveEnd = (scheduledEnd != null && scheduledEnd.isBefore(actualExit)) ? scheduledEnd : actualExit;
        long baseMinutes = Math.max(1, Duration.between(entryTime, effectiveEnd).toMinutes());
        long baseHours = Math.max(1, (long) Math.ceil(baseMinutes / 60.0));
        BigDecimal baseAmount = rate.hourlyRate().multiply(BigDecimal.valueOf(baseHours));

        if (scheduledEnd != null && actualExit.isAfter(scheduledEnd)) {
            long overstayMinutes = Duration.between(scheduledEnd, actualExit).toMinutes();
            if (overstayMinutes > GRACE_MINUTES) {
                long penaltyHours = (long) Math.ceil(overstayMinutes / 60.0);
                BigDecimal overstayAmount = rate.overstayHourlyPenalty().multiply(BigDecimal.valueOf(penaltyHours));
                return baseAmount.add(overstayAmount).setScale(2, RoundingMode.HALF_UP);
            }
        }
        return baseAmount.setScale(2, RoundingMode.HALF_UP);
    }
}