package com.hcl.parking.booking.strategy;

import com.hcl.parking.booking.dto.BookingDtos.RemoteRateCardDto;
import com.hcl.parking.booking.dto.BookingDtos.TimeWindow;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;

@Component
public class FlatDailyPricingStrategy implements PricingStrategy {

    @Override
    public String mode() {
        return "FLAT";
    }

    @Override
    public BigDecimal calculateBookingFee(RemoteRateCardDto rate, TimeWindow window) {
        long days = Math.max(1, (long) Math.ceil(window.durationMinutes() / 1440.0));
        return rate.flatDailyRate().multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateFinalExitFee(
            RemoteRateCardDto rate, Instant entryTime, Instant scheduledEnd, Instant actualExit) {
        long totalMinutes = Math.max(1, Duration.between(entryTime, actualExit).toMinutes());
        long days = Math.max(1, (long) Math.ceil(totalMinutes / 1440.0));
        return rate.flatDailyRate().multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
    }
}