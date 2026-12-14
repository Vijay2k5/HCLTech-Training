package com.hcl.parking.strategy;

import com.hcl.parking.model.ParkingSlot;
import com.hcl.parking.model.TimeWindow;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface PricingStrategy {
    BigDecimal calculateEstimatedFee(ParkingSlot slot, TimeWindow window);
    BigDecimal calculateFinalFee(ParkingSlot slot, TimeWindow bookedWindow, LocalDateTime actualExit);
}