package com.hcl.parking.lot.factory;

import com.hcl.parking.lot.entity.Lot;
import com.hcl.parking.lot.entity.Slot;
import com.hcl.parking.lot.entity.SlotStatus;
import com.hcl.parking.lot.entity.SlotType;
import com.hcl.parking.lot.entity.SlotTypeCode;
import org.springframework.stereotype.Component;

@Component
public class SlotFactory {

    public Slot createSlot(Lot lot, SlotType slotType, String rawCode, int floorLevel, Boolean fastCharger) {
        Slot slot = new Slot();
        slot.setLot(lot);
        slot.setSlotType(slotType);
        slot.setSlotCode(normalizePrefix(slotType.getCode(), rawCode));
        slot.setFloorLevel(floorLevel);
        slot.setStatus(SlotStatus.AVAILABLE);

        // Domain-specific defaults per SlotType
        if (slotType.getCode() == SlotTypeCode.EV) {
            slot.setHasFastCharger(fastCharger != null ? fastCharger : true);
        } else {
            slot.setHasFastCharger(false);
        }
        return slot;
    }

    private String normalizePrefix(SlotTypeCode code, String rawCode) {
        String clean = rawCode.strip().toUpperCase();
        String expectedPrefix = switch (code) {
            case CAR -> "C-";
            case BIKE -> "B-";
            case EV -> "EV-";
        };
        return clean.startsWith(expectedPrefix) ? clean : expectedPrefix + clean;
    }
}