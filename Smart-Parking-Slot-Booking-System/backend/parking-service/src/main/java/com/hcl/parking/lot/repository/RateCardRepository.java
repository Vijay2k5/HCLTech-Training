package com.hcl.parking.lot.repository;

import com.hcl.parking.lot.entity.RateCard;
import com.hcl.parking.lot.entity.SlotTypeCode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RateCardRepository extends JpaRepository<RateCard, Long> {
    List<RateCard> findByLotId(Long lotId);
    Optional<RateCard> findTopByLotIdAndSlotTypeCodeOrderByEffectiveFromDesc(Long lotId, SlotTypeCode code);
}