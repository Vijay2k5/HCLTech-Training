package com.hcl.parking.lot.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "rate_card")
public class RateCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lot_id", nullable = false)
    private Lot lot;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "slot_type_id", nullable = false)
    private SlotType slotType;

    @Column(name = "hourly_rate", nullable = false, precision = 12, scale = 2)
    private BigDecimal hourlyRate;

    @Column(name = "flat_daily_rate", nullable = false, precision = 12, scale = 2)
    private BigDecimal flatDailyRate;

    @Column(name = "monthly_pass_rate", nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlyPassRate;

    @Column(name = "overstay_hourly_penalty", nullable = false, precision = 12, scale = 2)
    private BigDecimal overstayHourlyPenalty;

    @Column(name = "effective_from", nullable = false)
    private Instant effectiveFrom;

    public Long getId() { return id; }
    public Lot getLot() { return lot; }
    public void setLot(Lot lot) { this.lot = lot; }
    public SlotType getSlotType() { return slotType; }
    public void setSlotType(SlotType slotType) { this.slotType = slotType; }
    public BigDecimal getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(BigDecimal hourlyRate) { this.hourlyRate = hourlyRate; }
    public BigDecimal getFlatDailyRate() { return flatDailyRate; }
    public void setFlatDailyRate(BigDecimal flatDailyRate) { this.flatDailyRate = flatDailyRate; }
    public BigDecimal getMonthlyPassRate() { return monthlyPassRate; }
    public void setMonthlyPassRate(BigDecimal monthlyPassRate) { this.monthlyPassRate = monthlyPassRate; }
    public BigDecimal getOverstayHourlyPenalty() { return overstayHourlyPenalty; }
    public void setOverstayHourlyPenalty(BigDecimal overstayHourlyPenalty) { this.overstayHourlyPenalty = overstayHourlyPenalty; }
    public Instant getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(Instant effectiveFrom) { this.effectiveFrom = effectiveFrom; }
}