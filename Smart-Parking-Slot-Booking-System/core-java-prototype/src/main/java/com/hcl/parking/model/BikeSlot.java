package com.hcl.parking.model;

import java.math.BigDecimal;

public class BikeSlot extends ParkingSlot {
    public BikeSlot(String slotId, String lotName, BigDecimal baseHourlyRate) {
        super(slotId, lotName, SlotType.BIKE, baseHourlyRate);
    }

    @Override
    public BigDecimal getEffectiveHourlyRate() {
        return getBaseHourlyRate();
    }
}