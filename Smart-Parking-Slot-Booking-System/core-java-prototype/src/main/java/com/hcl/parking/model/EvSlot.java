package com.hcl.parking.model;

import com.hcl.parking.util.ParkingConstants;
import java.math.BigDecimal;

public class EvSlot extends ParkingSlot {
    private final boolean fastChargerAvailable;

    public EvSlot(String slotId, String lotName, BigDecimal baseHourlyRate, boolean fastChargerAvailable) {
        super(slotId, lotName, SlotType.EV, baseHourlyRate);
        this.fastChargerAvailable = fastChargerAvailable;
    }

    @Override
    public BigDecimal getEffectiveHourlyRate() {
        if (fastChargerAvailable) {
            return getBaseHourlyRate().add(ParkingConstants.EV_CHARGING_SURCHARGE_PER_HOUR);
        }
        return getBaseHourlyRate();
    }

    public boolean isFastChargerAvailable() {
        return fastChargerAvailable;
    }
}