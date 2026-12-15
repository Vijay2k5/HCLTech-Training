package com.hcl.parking.booking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "entry_exit")
public class EntryExit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Column(name = "lot_id", nullable = false)
    private Long lotId;

    @Column(name = "slot_id", nullable = false)
    private Long slotId;

    @Column(name = "slot_type_code", nullable = false, length = 20)
    private String slotTypeCode;

    @Column(name = "vehicle_plate", nullable = false, length = 20)
    private String vehiclePlate;

    @Column(name = "entry_time", nullable = false)
    private Instant entryTime;

    @Column(name = "exit_time")
    private Instant exitTime;

    @Column(name = "overstay_minutes", nullable = false)
    private Integer overstayMinutes = 0;

    @Column(name = "total_fee", precision = 12, scale = 2)
    private BigDecimal totalFee;

    @Column(name = "recorded_by_operator_id", nullable = false)
    private Long recordedByOperatorId;

    public Long getId() { return id; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public Long getLotId() { return lotId; }
    public void setLotId(Long lotId) { this.lotId = lotId; }
    public Long getSlotId() { return slotId; }
    public void setSlotId(Long slotId) { this.slotId = slotId; }
    public String getSlotTypeCode() { return slotTypeCode; }
    public void setSlotTypeCode(String slotTypeCode) { this.slotTypeCode = slotTypeCode; }
    public String getVehiclePlate() { return vehiclePlate; }
    public void setVehiclePlate(String vehiclePlate) { this.vehiclePlate = vehiclePlate; }
    public Instant getEntryTime() { return entryTime; }
    public void setEntryTime(Instant entryTime) { this.entryTime = entryTime; }
    public Instant getExitTime() { return exitTime; }
    public void setExitTime(Instant exitTime) { this.exitTime = exitTime; }
    public Integer getOverstayMinutes() { return overstayMinutes; }
    public void setOverstayMinutes(Integer overstayMinutes) { this.overstayMinutes = overstayMinutes; }
    public BigDecimal getTotalFee() { return totalFee; }
    public void setTotalFee(BigDecimal totalFee) { this.totalFee = totalFee; }
    public Long getRecordedByOperatorId() { return recordedByOperatorId; }
    public void setRecordedByOperatorId(Long recordedByOperatorId) { this.recordedByOperatorId = recordedByOperatorId; }
}