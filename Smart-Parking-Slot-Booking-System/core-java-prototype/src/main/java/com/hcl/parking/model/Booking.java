package com.hcl.parking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Booking {
    public enum Status { CONFIRMED, ACTIVE, COMPLETED, CANCELLED }

    private final String bookingId;
    private final String slotId;
    private final String vehiclePlate;
    private final TimeWindow timeWindow;
    private final BigDecimal estimatedAmount;
    private Status status;
    private LocalDateTime actualEntryTime;
    private LocalDateTime actualExitTime;
    private BigDecimal finalAmountPaid;

    public Booking(String bookingId, String slotId, String vehiclePlate,
                   TimeWindow timeWindow, BigDecimal estimatedAmount) {
        this.bookingId = bookingId;
        this.slotId = slotId;
        this.vehiclePlate = vehiclePlate;
        this.timeWindow = timeWindow;
        this.estimatedAmount = estimatedAmount;
        this.status = Status.CONFIRMED;
    }

    public String getBookingId() { return bookingId; }
    public String getSlotId() { return slotId; }
    public String getVehiclePlate() { return vehiclePlate; }
    public TimeWindow getTimeWindow() { return timeWindow; }
    public BigDecimal getEstimatedAmount() { return estimatedAmount; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public LocalDateTime getActualEntryTime() { return actualEntryTime; }
    public void setActualEntryTime(LocalDateTime actualEntryTime) { this.actualEntryTime = actualEntryTime; }
    public LocalDateTime getActualExitTime() { return actualExitTime; }
    public void setActualExitTime(LocalDateTime actualExitTime) { this.actualExitTime = actualExitTime; }
    public BigDecimal getFinalAmountPaid() { return finalAmountPaid; }
    public void setFinalAmountPaid(BigDecimal finalAmountPaid) { this.finalAmountPaid = finalAmountPaid; }

    @Override
    public String toString() {
        return String.format("Booking[%s | Slot: %s | Vehicle: %s | Window: %s to %s | Status: %s | Est: ₹%s]",
                bookingId, slotId, vehiclePlate, timeWindow.start(), timeWindow.end(), status, estimatedAmount);
    }
}