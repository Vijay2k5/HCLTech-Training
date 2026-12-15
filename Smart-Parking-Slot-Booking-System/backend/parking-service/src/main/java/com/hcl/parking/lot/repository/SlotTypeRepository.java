package com.hcl.parking.lot.repository;

import com.hcl.parking.lot.entity.SlotType;
import com.hcl.parking.lot.entity.SlotTypeCode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SlotTypeRepository extends JpaRepository<SlotType, Long> {
    Optional<SlotType> findByCode(SlotTypeCode code);
}