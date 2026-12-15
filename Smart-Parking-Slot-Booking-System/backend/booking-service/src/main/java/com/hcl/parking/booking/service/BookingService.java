package com.hcl.parking.booking.service;

import com.hcl.parking.booking.builder.ParkingReceipt;
import com.hcl.parking.booking.client.ParkingServiceClient;
import com.hcl.parking.booking.dto.BookingDtos.*;
import com.hcl.parking.booking.entity.*;
import com.hcl.parking.booking.repository.*;
import com.hcl.parking.booking.strategy.PricingStrategy;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BookingService {
    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final EntryExitRepository entryExitRepository;
    private final MonthlyPassRepository passRepository;
    private final PaymentRepository paymentRepository;
    private final ParkingServiceClient parkingClient;
    private final Map<String, PricingStrategy> strategyMap;

    public BookingService(BookingRepository bookingRepository,
                          EntryExitRepository entryExitRepository,
                          MonthlyPassRepository passRepository,
                          PaymentRepository paymentRepository,
                          ParkingServiceClient parkingClient,
                          List<PricingStrategy> strategies) {
        this.bookingRepository = bookingRepository;
        this.entryExitRepository = entryExitRepository;
        this.passRepository = passRepository;
        this.paymentRepository = paymentRepository;
        this.parkingClient = parkingClient;
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(PricingStrategy::mode, Function.identity()));
    }

    // FR3 & FR4: Advance Slot Booking with Atomic Overlap Check (NFR-05)
    @Transactional
    public BookingResponse createBooking(Long driverId, CreateBookingRequest req) {
        TimeWindow window = new TimeWindow(req.startTime(), req.endTime());
        String normalizedPlate = req.vehiclePlate().strip().toUpperCase();
        String mode = (req.pricingMode() != null) ? req.pricingMode().toUpperCase() : "HOURLY";

        RemoteSlotDto slot = parkingClient.getSlot(req.slotId());
        if (!Objects.equals(slot.lotId(), req.lotId())) {
            throw new IllegalArgumentException("Slot does not belong to the specified parking lot.");
        }
        if ("MAINTENANCE".equalsIgnoreCase(slot.status())) {
            throw new IllegalStateException("Slot " + slot.slotCode() + " is under maintenance.");
        }

        // Pessimistic lock query prevents concurrent overlapping bookings on the same slot
        List<Booking> conflicts = bookingRepository.findOverlappingBookingsForUpdate(
                req.slotId(),
                List.of(BookingStatus.CONFIRMED, BookingStatus.ACTIVE),
                window.start(),
                window.end()
        );
        if (!conflicts.isEmpty()) {
            throw new IllegalStateException("Slot " + slot.slotCode() + " is already booked for the requested window.");
        }

        boolean hasActivePass = passRepository
                .findFirstByLotIdAndVehiclePlateIgnoreCaseAndStatusAndValidUntilAfter(
                        req.lotId(), normalizedPlate, PassStatus.ACTIVE, Instant.now())
                .isPresent();

        RemoteRateCardDto rate = parkingClient.getActiveRate(req.lotId(), slot.slotType());
        PricingStrategy strategy = hasActivePass
                ? strategyMap.get("PASS")
                : strategyMap.getOrDefault(mode, strategyMap.get("HOURLY"));

        BigDecimal estimatedFee = strategy.calculateBookingFee(rate, window);

        Booking booking = new Booking();
        booking.setBookingRef("BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        booking.setDriverId(driverId);
        booking.setLotId(req.lotId());
        booking.setSlotId(req.slotId());
        booking.setSlotTypeCode(slot.slotType());
        booking.setVehiclePlate(normalizedPlate);
        booking.setPricingMode(hasActivePass ? "PASS" : mode);
        booking.setStartTime(window.start());
        booking.setEndTime(window.end());
        booking.setEstimatedAmount(estimatedFee);
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking saved = bookingRepository.save(booking);
        log.info("Created booking ref={} slotId={}", saved.getBookingRef(), saved.getSlotId());
        return toBookingResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> getMyBookings(Long driverId, Pageable pageable) {
        return bookingRepository.findByDriverIdOrderByStartTimeDesc(driverId, pageable)
                .map(this::toBookingResponse);
    }

    @Transactional
    public BookingResponse cancelBooking(Long driverId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found: " + bookingId));
        if (!Objects.equals(booking.getDriverId(), driverId)) {
            throw new AccessDeniedException("You can only cancel your own bookings.");
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Only CONFIRMED bookings can be cancelled.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return toBookingResponse(bookingRepository.save(booking));
    }

    // FR5: Operator Gate Entry (Walk-in or Booked)
    @Transactional
    public EntryExitResponse recordGateEntry(Long operatorId, String bearerToken, GateEntryRequest req) {
        String plate = req.vehiclePlate().strip().toUpperCase();
        if (entryExitRepository.findFirstByVehiclePlateIgnoreCaseAndExitTimeIsNull(plate).isPresent()) {
            throw new IllegalStateException("Vehicle " + plate + " is already checked into a parking lot.");
        }

        RemoteSlotDto slot = parkingClient.getSlot(req.slotId());
        Booking linkedBooking = null;

        if (req.bookingRef() != null && !req.bookingRef().isBlank()) {
            linkedBooking = bookingRepository.findByBookingRef(req.bookingRef().strip().toUpperCase())
                    .orElseThrow(() -> new EntityNotFoundException("Booking ref not found: " + req.bookingRef()));
            if (linkedBooking.getStatus() != BookingStatus.CONFIRMED) {
                throw new IllegalStateException("Booking is not in CONFIRMED state.");
            }
            linkedBooking.setStatus(BookingStatus.ACTIVE);
            bookingRepository.save(linkedBooking);
        }

        EntryExit session = new EntryExit();
        session.setBooking(linkedBooking);
        session.setLotId(req.lotId());
        session.setSlotId(req.slotId());
        session.setSlotTypeCode(slot.slotType());
        session.setVehiclePlate(plate);
        session.setEntryTime(Instant.now());
        session.setRecordedByOperatorId(operatorId);

        EntryExit saved = entryExitRepository.save(session);
        parkingClient.updateSlotStatus(bearerToken, req.slotId(), new SlotStatusPatchRequest("OCCUPIED"));

        return new EntryExitResponse(
                saved.getId(),
                linkedBooking != null ? linkedBooking.getBookingRef() : "WALK-IN",
                saved.getLotId(),
                saved.getSlotId(),
                saved.getVehiclePlate(),
                saved.getEntryTime(),
                null,
                0,
                null,
                "Vehicle checked in at slot " + slot.slotCode()
        );
    }

    // FR5 & FR6: Operator Gate Exit + Overstay Calculation + Receipt Builder
    @Transactional
    public EntryExitResponse recordGateExit(String bearerToken, GateExitRequest req) {
        String plate = req.vehiclePlate().strip().toUpperCase();
        EntryExit session = entryExitRepository.findFirstByVehiclePlateIgnoreCaseAndExitTimeIsNull(plate)
                .orElseThrow(() -> new EntityNotFoundException("No active gate session found for vehicle: " + plate));

        Instant exitTime = Instant.now();
        Booking booking = session.getBooking();
        Instant scheduledEnd = (booking != null) ? booking.getEndTime() : null;

        boolean hasActivePass = passRepository
                .findFirstByLotIdAndVehiclePlateIgnoreCaseAndStatusAndValidUntilAfter(
                        session.getLotId(), plate, PassStatus.ACTIVE, exitTime)
                .isPresent();

        String mode = hasActivePass ? "PASS" : (booking != null ? booking.getPricingMode() : "HOURLY");
        RemoteRateCardDto rate = parkingClient.getActiveRate(session.getLotId(), session.getSlotTypeCode());
        PricingStrategy strategy = strategyMap.getOrDefault(mode, strategyMap.get("HOURLY"));

        BigDecimal totalFee = strategy.calculateFinalExitFee(rate, session.getEntryTime(), scheduledEnd, exitTime);
        int overstayMins = (scheduledEnd != null && exitTime.isAfter(scheduledEnd))
                ? (int) Duration.between(scheduledEnd, exitTime).toMinutes()
                : 0;

        session.setExitTime(exitTime);
        session.setOverstayMinutes(overstayMins);
        session.setTotalFee(totalFee);
        entryExitRepository.save(session);

        if (booking != null) {
            booking.setStatus(BookingStatus.COMPLETED);
            bookingRepository.save(booking);
        }

        String txnRef = "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        Payment payment = new Payment();
        payment.setTransactionRef(txnRef);
        payment.setBookingId(booking != null ? booking.getId() : null);
        payment.setEntryExitId(session.getId());
        payment.setAmount(totalFee);
        payment.setPaymentMethod(req.paymentMethod());
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        paymentRepository.save(payment);

        parkingClient.updateSlotStatus(bearerToken, session.getSlotId(), new SlotStatusPatchRequest("AVAILABLE"));

        ParkingReceipt receipt = ParkingReceipt.builder()
                .transactionRef(txnRef)
                .vehiclePlate(plate)
                .lotId(session.getLotId())
                .slotId(session.getSlotId())
                .entryTime(session.getEntryTime())
                .exitTime(exitTime)
                .overstayMinutes(overstayMins)
                .totalPaid(totalFee)
                .paymentMethod(req.paymentMethod().name())
                .build();

        return new EntryExitResponse(
                session.getId(),
                booking != null ? booking.getBookingRef() : "WALK-IN",
                session.getLotId(),
                session.getSlotId(),
                plate,
                session.getEntryTime(),
                exitTime,
                overstayMins,
                totalFee,
                receipt.formatSummary()
        );
    }

    // FR7: Driver Monthly Pass Purchase
    @Transactional
    public PassResponse purchaseMonthlyPass(Long driverId, PurchasePassRequest req) {
        String plate = req.vehiclePlate().strip().toUpperCase();
        String slotType = req.slotTypeCode().toUpperCase();

        if (passRepository.findFirstByLotIdAndVehiclePlateIgnoreCaseAndStatusAndValidUntilAfter(
                req.lotId(), plate, PassStatus.ACTIVE, Instant.now()).isPresent()) {
            throw new IllegalStateException("An active monthly pass already exists for this vehicle at this lot.");
        }

        RemoteRateCardDto rate = parkingClient.getActiveRate(req.lotId(), slotType);
        Instant now = Instant.now();
        Instant validUntil = now.plus(Duration.ofDays(30));

        MonthlyPass pass = new MonthlyPass();
        pass.setDriverId(driverId);
        pass.setLotId(req.lotId());
        pass.setVehiclePlate(plate);
        pass.setSlotTypeCode(slotType);
        pass.setValidFrom(now);
        pass.setValidUntil(validUntil);
        pass.setAmountPaid(rate.monthlyPassRate());
        pass.setStatus(PassStatus.ACTIVE);
        MonthlyPass saved = passRepository.save(pass);

        Payment payment = new Payment();
        payment.setTransactionRef("PASS-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        payment.setPassId(saved.getId());
        payment.setAmount(rate.monthlyPassRate());
        payment.setPaymentMethod(req.paymentMethod());
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        paymentRepository.save(payment);

        return toPassResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PassResponse> getMyPasses(Long driverId) {
        return passRepository.findByDriverIdOrderByValidUntilDesc(driverId).stream()
                .map(this::toPassResponse)
                .toList();
    }

    // FR8: Admin Hourly Occupancy & Revenue Analytics (Java Streams Concept Hook)
    @Transactional(readOnly = true)
    public LotAnalyticsResponse getHourlyOccupancyAnalytics(Long lotId, Instant from, Instant to) {
        List<EntryExit> sessions = entryExitRepository.findByLotIdAndEntryTimeBetween(lotId, from, to);

        Map<Integer, List<EntryExit>> groupedByHour = sessions.stream()
                .collect(Collectors.groupingBy(s -> s.getEntryTime().atZone(ZoneOffset.UTC).getHour()));

        List<HourlyOccupancyPoint> breakdown = groupedByHour.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    BigDecimal hourRevenue = entry.getValue().stream()
                            .map(EntryExit::getTotalFee)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .setScale(2, RoundingMode.HALF_UP);
                    return new HourlyOccupancyPoint(entry.getKey(), entry.getValue().size(), hourRevenue);
                })
                .toList();

        BigDecimal totalRevenue = sessions.stream()
                .map(EntryExit::getTotalFee)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        return new LotAnalyticsResponse(lotId, sessions.size(), totalRevenue, breakdown);
    }

    private BookingResponse toBookingResponse(Booking b) {
        return new BookingResponse(
                b.getId(), b.getBookingRef(), b.getDriverId(), b.getLotId(), b.getSlotId(),
                b.getSlotTypeCode(), b.getVehiclePlate(), b.getPricingMode(),
                b.getStartTime(), b.getEndTime(), b.getEstimatedAmount(), b.getStatus()
        );
    }

    private PassResponse toPassResponse(MonthlyPass p) {
        return new PassResponse(
                p.getId(), p.getDriverId(), p.getLotId(), p.getVehiclePlate(),
                p.getSlotTypeCode(), p.getValidFrom(), p.getValidUntil(), p.getAmountPaid(), p.getStatus()
        );
    }
}