package com.hcl.parking.model;

import java.math.BigDecimal;

public class CarSlot extends ParkingSlot {
    public CarSlot(String slotId, String lotName, BigDecimal baseHourlyRate) {
        super(slotId, lotName, SlotType.CAR, baseHourlyRate);
    }

    @Override
    public BigDecimal getEffectiveHourlyRate() {
        return getBaseHourlyRate();
    }
}