package com.hcl.parking.model;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class ParkingSlot implements Comparable<ParkingSlot> {
    private final String slotId;
    private final String lotName;
    private final SlotType slotType;
    private final BigDecimal baseHourlyRate;
    private boolean occupied;

    protected ParkingSlot(String slotId, String lotName, SlotType slotType, BigDecimal baseHourlyRate) {
        this.slotId = Objects.requireNonNull(slotId, "slotId cannot be null");
        this.lotName = Objects.requireNonNull(lotName, "lotName cannot be null");
        this.slotType = Objects.requireNonNull(slotType, "slotType cannot be null");
        this.baseHourlyRate = Objects.requireNonNull(baseHourlyRate, "baseHourlyRate cannot be null");
        this.occupied = false;
    }

    public abstract BigDecimal getEffectiveHourlyRate();

    public String getSlotId() { return slotId; }
    public String getLotName() { return lotName; }
    public SlotType getSlotType() { return slotType; }
    public BigDecimal getBaseHourlyRate() { return baseHourlyRate; }
    public boolean isOccupied() { return occupied; }
    public void setOccupied(boolean occupied) { this.occupied = occupied; }

    @Override
    public int compareTo(ParkingSlot other) {
        return this.slotId.compareTo(other.slotId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ParkingSlot that)) return false;
        return Objects.equals(slotId, that.slotId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(slotId);
    }

    @Override
    public String toString() {
        return String.format("[%s | Lot: %s | Type: %s | Rate: ₹%s/hr | Occupied: %s]",
                slotId, lotName, slotType, getEffectiveHourlyRate(), occupied);
    }
}