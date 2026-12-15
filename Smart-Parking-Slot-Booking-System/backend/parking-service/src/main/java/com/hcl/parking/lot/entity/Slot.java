package com.hcl.parking.lot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "slot", uniqueConstraints = @UniqueConstraint(columnNames = {"lot_id", "slot_code"}))
public class Slot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lot_id", nullable = false)
    private Lot lot;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "slot_type_id", nullable = false)
    private SlotType slotType;

    @Column(name = "slot_code", nullable = false, length = 20)
    private String slotCode;

    @Column(name = "floor_level", nullable = false)
    private Integer floorLevel = 0;

    @Column(name = "has_fast_charger", nullable = false)
    private boolean hasFastCharger = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SlotStatus status = SlotStatus.AVAILABLE;

    @Version
    private Long version;

    public Long getId() { return id; }
    public Lot getLot() { return lot; }
    public void setLot(Lot lot) { this.lot = lot; }
    public SlotType getSlotType() { return slotType; }
    public void setSlotType(SlotType slotType) { this.slotType = slotType; }
    public String getSlotCode() { return slotCode; }
    public void setSlotCode(String slotCode) { this.slotCode = slotCode; }
    public Integer getFloorLevel() { return floorLevel; }
    public void setFloorLevel(Integer floorLevel) { this.floorLevel = floorLevel; }
    public boolean isHasFastCharger() { return hasFastCharger; }
    public void setHasFastCharger(boolean hasFastCharger) { this.hasFastCharger = hasFastCharger; }
    public SlotStatus getStatus() { return status; }
    public void setStatus(SlotStatus status) { this.status = status; }
    public Long getVersion() { return version; }
}