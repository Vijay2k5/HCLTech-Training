package com.hcl.parking.booking.strategy;

import com.hcl.parking.booking.dto.BookingDtos.RemoteRateCardDto;
import com.hcl.parking.booking.dto.BookingDtos.TimeWindow;
import java.math.BigDecimal;
import java.time.Instant;

public interface PricingStrategy {
    String mode();
    BigDecimal calculateBookingFee(RemoteRateCardDto rate, TimeWindow window);
    BigDecimal calculateFinalExitFee(RemoteRateCardDto rate, Instant entryTime, Instant scheduledEnd, Instant actualExit);
}