package com.hcl.parking.lot.service;

import com.hcl.parking.lot.dto.ParkingDtos.*;
import com.hcl.parking.lot.entity.*;
import com.hcl.parking.lot.factory.SlotFactory;
import com.hcl.parking.lot.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ParkingLotService {
    private static final Logger log = LoggerFactory.getLogger(ParkingLotService.class);

    private final LotRepository lotRepository;
    private final SlotTypeRepository slotTypeRepository;
    private final SlotRepository slotRepository;
    private final RateCardRepository rateCardRepository;
    private final SlotFactory slotFactory;

    public ParkingLotService(LotRepository lotRepository,
                             SlotTypeRepository slotTypeRepository,
                             SlotRepository slotRepository,
                             RateCardRepository rateCardRepository,
                             SlotFactory slotFactory) {
        this.lotRepository = lotRepository;
        this.slotTypeRepository = slotTypeRepository;
        this.slotRepository = slotRepository;
        this.rateCardRepository = rateCardRepository;
        this.slotFactory = slotFactory;
    }

    @Transactional
    public LotResponse createLot(Long operatorId, CreateLotRequest req) {
        Lot lot = new Lot();
        lot.setOperatorId(operatorId);
        lot.setName(req.name().strip());
        lot.setAddress(req.address().strip());
        lot.setCity(req.city().strip());
        lot.setTotalCapacity(req.totalCapacity());
        Lot saved = lotRepository.save(lot);
        log.info("Created parking lot id={} city={}", saved.getId(), saved.getCity());
        return toLotResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<LotResponse> listLots(String city, Pageable pageable) {
        Page<Lot> page = (city != null && !city.isBlank())
                ? lotRepository.findByCityIgnoreCaseAndActiveTrue(city.strip(), pageable)
                : lotRepository.findByActiveTrue(pageable);
        return page.map(this::toLotResponse);
    }

    @Transactional
    public SlotResponse addSlot(Long lotId, CreateSlotRequest req) {
        Lot lot = lotRepository.findById(lotId)
                .orElseThrow(() -> new EntityNotFoundException("Lot not found: " + lotId));
        SlotType slotType = slotTypeRepository.findByCode(req.slotType())
                .orElseThrow(() -> new EntityNotFoundException("SlotType not found: " + req.slotType()));

        Slot slot = slotFactory.createSlot(lot, slotType, req.slotCode(), req.floorLevel(), req.hasFastCharger());
        if (slotRepository.existsByLotIdAndSlotCodeIgnoreCase(lotId, slot.getSlotCode())) {
            throw new IllegalStateException("Slot code already exists in this lot: " + slot.getSlotCode());
        }

        Slot saved = slotRepository.save(slot);
        return toSlotResponse(saved);
    }

    @Transactional(readOnly = true)
    public LotAvailabilityResponse getLotAvailability(Long lotId) {
        Lot lot = lotRepository.findById(lotId)
                .orElseThrow(() -> new EntityNotFoundException("Lot not found: " + lotId));
        List<Slot> slots = slotRepository.findByLotIdWithType(lotId);
        long availableCount = slots.stream().filter(s -> s.getStatus() == SlotStatus.AVAILABLE).count();
        List<SlotResponse> slotDtos = slots.stream().map(this::toSlotResponse).toList();
        return new LotAvailabilityResponse(
                lot.getId(), lot.getName(), lot.getCity(), slots.size(), availableCount, slotDtos);
    }

    @Transactional(readOnly = true)
    public SlotResponse getSlotById(Long slotId) {
        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new EntityNotFoundException("Slot not found: " + slotId));
        return toSlotResponse(slot);
    }

    @Transactional
    public SlotResponse updateSlotStatus(Long slotId, SlotStatus newStatus) {
        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new EntityNotFoundException("Slot not found: " + slotId));
        slot.setStatus(newStatus);
        return toSlotResponse(slotRepository.save(slot));
    }

    @Transactional
    public RateCardResponse configureRateCard(Long lotId, UpsertRateCardRequest req) {
        Lot lot = lotRepository.findById(lotId)
                .orElseThrow(() -> new EntityNotFoundException("Lot not found: " + lotId));
        SlotType slotType = slotTypeRepository.findByCode(req.slotType())
                .orElseThrow(() -> new EntityNotFoundException("SlotType not found: " + req.slotType()));

        RateCard card = new RateCard();
        card.setLot(lot);
        card.setSlotType(slotType);
        card.setHourlyRate(req.hourlyRate());
        card.setFlatDailyRate(req.flatDailyRate());
        card.setMonthlyPassRate(req.monthlyPassRate());
        card.setOverstayHourlyPenalty(req.overstayHourlyPenalty());
        card.setEffectiveFrom(Instant.now());

        RateCard saved = rateCardRepository.save(card);
        return toRateCardResponse(saved);
    }

    @Transactional(readOnly = true)
    public RateCardResponse getActiveRateCard(Long lotId, SlotTypeCode slotType) {
        RateCard card = rateCardRepository.findTopByLotIdAndSlotTypeCodeOrderByEffectiveFromDesc(lotId, slotType)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No rate card configured for lot=" + lotId + " slotType=" + slotType));
        return toRateCardResponse(card);
    }

    private LotResponse toLotResponse(Lot lot) {
        return new LotResponse(lot.getId(), lot.getOperatorId(), lot.getName(),
                lot.getAddress(), lot.getCity(), lot.getTotalCapacity(), lot.isActive());
    }

    private SlotResponse toSlotResponse(Slot s) {
        return new SlotResponse(s.getId(), s.getLot().getId(), s.getSlotType().getCode(),
                s.getSlotCode(), s.getFloorLevel(), s.isHasFastCharger(), s.getStatus());
    }

    private RateCardResponse toRateCardResponse(RateCard rc) {
        return new RateCardResponse(rc.getId(), rc.getLot().getId(), rc.getSlotType().getCode(),
                rc.getHourlyRate(), rc.getFlatDailyRate(), rc.getMonthlyPassRate(),
                rc.getOverstayHourlyPenalty(), rc.getEffectiveFrom());
    }
}