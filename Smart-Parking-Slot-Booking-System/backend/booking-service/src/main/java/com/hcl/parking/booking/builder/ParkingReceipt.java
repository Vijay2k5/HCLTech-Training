package com.hcl.parking.booking.builder;

import java.math.BigDecimal;
import java.time.Instant;

public final class ParkingReceipt {
    private final String transactionRef;
    private final String vehiclePlate;
    private final Long lotId;
    private final Long slotId;
    private final Instant entryTime;
    private final Instant exitTime;
    private final int overstayMinutes;
    private final BigDecimal totalPaid;
    private final String paymentMethod;

    private ParkingReceipt(Builder builder) {
        this.transactionRef = builder.transactionRef;
        this.vehiclePlate = builder.vehiclePlate;
        this.lotId = builder.lotId;
        this.slotId = builder.slotId;
        this.entryTime = builder.entryTime;
        this.exitTime = builder.exitTime;
        this.overstayMinutes = builder.overstayMinutes;
        this.totalPaid = builder.totalPaid;
        this.paymentMethod = builder.paymentMethod;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String formatSummary() {
        return String.format(
                "RECEIPT[%s] | Plate: %s | Lot #%d Slot #%d | In: %s | Out: %s | Overstay: %d min | Paid: ₹%s (%s)",
                transactionRef, vehiclePlate, lotId, slotId, entryTime, exitTime, overstayMinutes, totalPaid, paymentMethod
        );
    }

    public static final class Builder {
        private String transactionRef;
        private String vehiclePlate;
        private Long lotId;
        private Long slotId;
        private Instant entryTime;
        private Instant exitTime;
        private int overstayMinutes;
        private BigDecimal totalPaid;
        private String paymentMethod;

        public Builder transactionRef(String transactionRef) { this.transactionRef = transactionRef; return this; }
        public Builder vehiclePlate(String vehiclePlate) { this.vehiclePlate = vehiclePlate; return this; }
        public Builder lotId(Long lotId) { this.lotId = lotId; return this; }
        public Builder slotId(Long slotId) { this.slotId = slotId; return this; }
        public Builder entryTime(Instant entryTime) { this.entryTime = entryTime; return this; }
        public Builder exitTime(Instant exitTime) { this.exitTime = exitTime; return this; }
        public Builder overstayMinutes(int overstayMinutes) { this.overstayMinutes = overstayMinutes; return this; }
        public Builder totalPaid(BigDecimal totalPaid) { this.totalPaid = totalPaid; return this; }
        public Builder paymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; return this; }

        public ParkingReceipt build() {
            return new ParkingReceipt(this);
        }
    }
}