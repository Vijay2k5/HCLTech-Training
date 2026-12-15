package com.hcl.parking.lot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "slot_type")
public class SlotType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 20)
    private SlotTypeCode code;

    @Column(nullable = false, length = 100)
    private String description;

    public Long getId() { return id; }
    public SlotTypeCode getCode() { return code; }
    public void setCode(SlotTypeCode code) { this.code = code; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}