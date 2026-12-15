package com.hcl.parking.booking.strategy;

import com.hcl.parking.booking.dto.BookingDtos.RemoteRateCardDto;
import com.hcl.parking.booking.dto.BookingDtos.TimeWindow;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Component
public class MonthlyPassPricingStrategy implements PricingStrategy {

    @Override
    public String mode() {
        return "PASS";
    }

    @Override
    public BigDecimal calculateBookingFee(RemoteRateCardDto rate, TimeWindow window) {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateFinalExitFee(
            RemoteRateCardDto rate, Instant entryTime, Instant scheduledEnd, Instant actualExit) {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}