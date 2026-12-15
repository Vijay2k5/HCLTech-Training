package com.hcl.parking.lot.repository;

import com.hcl.parking.lot.entity.Slot;
import com.hcl.parking.lot.entity.SlotStatus;
import com.hcl.parking.lot.entity.SlotTypeCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface SlotRepository extends JpaRepository<Slot, Long> {
    @Query("SELECT s FROM Slot s JOIN FETCH s.slotType WHERE s.lot.id = :lotId ORDER BY s.slotCode")
    List<Slot> findByLotIdWithType(@Param("lotId") Long lotId);

    List<Slot> findByLotIdAndStatus(Long lotId, SlotStatus status);

    List<Slot> findByLotIdAndSlotTypeCode(Long lotId, SlotTypeCode code);

    boolean existsByLotIdAndSlotCodeIgnoreCase(Long lotId, String slotCode);
}