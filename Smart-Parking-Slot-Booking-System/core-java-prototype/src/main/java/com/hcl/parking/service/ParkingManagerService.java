package com.hcl.parking.service;

import com.hcl.parking.exception.InvalidVehicleNumberException;
import com.hcl.parking.exception.SlotUnavailableException;
import com.hcl.parking.model.Booking;
import com.hcl.parking.model.ParkingSlot;
import com.hcl.parking.model.SlotType;
import com.hcl.parking.model.TimeWindow;
import com.hcl.parking.repository.CrudRepository;
import com.hcl.parking.strategy.PricingStrategy;
import com.hcl.parking.util.ParkingConstants;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

public class ParkingManagerService {
    private final CrudRepository<ParkingSlot, String> slotRepository;
    private final CrudRepository<Booking, String> bookingRepository;
    private PricingStrategy pricingStrategy;

    // Set ensures O(1) duplicate check for currently parked vehicles
    private final Set<String> activeParkedVehicles = new HashSet<>();
    // Queue manages walk-in waitlist FIFO when all slots are busy
    private final Queue<String> walkInWaitlist = new ArrayDeque<>();

    private static final Pattern PLATE_PATTERN = Pattern.compile(ParkingConstants.VEHICLE_PLATE_REGEX);

    public ParkingManagerService(CrudRepository<ParkingSlot, String> slotRepository,
                                 CrudRepository<Booking, String> bookingRepository,
                                 PricingStrategy pricingStrategy) {
        this.slotRepository = slotRepository;
        this.bookingRepository = bookingRepository;
        this.pricingStrategy = pricingStrategy;
    }

    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
    }

    public void registerSlot(ParkingSlot slot) {
        slotRepository.save(slot.getSlotId(), slot);
    }

    public List<ParkingSlot> getAvailableSlots(SlotType type, TimeWindow requestedWindow) {
        return slotRepository.findAll().stream()
                .filter(slot -> slot.getSlotType() == type)
                .filter(slot -> isSlotFreeForWindow(slot.getSlotId(), requestedWindow))
                .sorted(Comparator.comparing(ParkingSlot::getEffectiveHourlyRate))
                .toList();
    }

    // FLOW 1: Advance Slot Booking with Overlap Check
    public Booking bookSlot(String slotId, String rawPlate, TimeWindow window) throws SlotUnavailableException {
        String plate = normalizeAndValidatePlate(rawPlate);

        ParkingSlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new SlotUnavailableException("Slot ID does not exist: " + slotId));

        if (!isSlotFreeForWindow(slotId, window)) {
            throw new SlotUnavailableException(
                    "Slot " + slotId + " is already booked during " + window.start() + " to " + window.end());
        }

        BigDecimal estimatedFee = pricingStrategy.calculateEstimatedFee(slot, window);
        String bookingId = "BK-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Booking booking = new Booking(bookingId, slotId, plate, window, estimatedFee);
        return bookingRepository.save(bookingId, booking);
    }

    // FLOW 2A: Vehicle Gate Entry
    public Booking recordEntry(String bookingId, LocalDateTime entryTime) throws SlotUnavailableException {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new SlotUnavailableException("Booking not found: " + bookingId));

        if (booking.getStatus() != Booking.Status.CONFIRMED) {
            throw new SlotUnavailableException("Booking cannot be checked in. Current status: " + booking.getStatus());
        }
        if (activeParkedVehicles.contains(booking.getVehiclePlate())) {
            throw new SlotUnavailableException("Vehicle " + booking.getVehiclePlate() + " is already inside the lot.");
        }

        ParkingSlot slot = slotRepository.findById(booking.getSlotId())
                .orElseThrow(() -> new SlotUnavailableException("Assigned slot missing."));

        slot.setOccupied(true);
        booking.setStatus(Booking.Status.ACTIVE);
        booking.setActualEntryTime(entryTime);
        activeParkedVehicles.add(booking.getVehiclePlate());

        return booking;
    }

    // FLOW 2B: Vehicle Gate Exit & Overstay Fee Calculation
    public Booking recordExit(String bookingId, LocalDateTime exitTime) throws SlotUnavailableException {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new SlotUnavailableException("Booking not found: " + bookingId));

        if (booking.getStatus() != Booking.Status.ACTIVE) {
            throw new SlotUnavailableException("Booking is not active. Current status: " + booking.getStatus());
        }
        if (exitTime.isBefore(booking.getActualEntryTime())) {
            throw new IllegalArgumentException("Exit time cannot be before actual entry time.");
        }

        ParkingSlot slot = slotRepository.findById(booking.getSlotId())
                .orElseThrow(() -> new SlotUnavailableException("Assigned slot missing."));

        BigDecimal finalFee = pricingStrategy.calculateFinalFee(slot, booking.getTimeWindow(), exitTime);

        slot.setOccupied(false);
        booking.setStatus(Booking.Status.COMPLETED);
        booking.setActualExitTime(exitTime);
        booking.setFinalAmountPaid(finalFee);
        activeParkedVehicles.remove(booking.getVehiclePlate());

        return booking;
    }

    public void joinWalkInWaitlist(String rawPlate) {
        String plate = normalizeAndValidatePlate(rawPlate);
        walkInWaitlist.offer(plate);
    }

    public String pollNextFromWaitlist() {
        return walkInWaitlist.poll();
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    private boolean isSlotFreeForWindow(String slotId, TimeWindow candidate) {
        return bookingRepository.findAll().stream()
                .filter(b -> b.getSlotId().equals(slotId))
                .filter(b -> b.getStatus() == Booking.Status.CONFIRMED || b.getStatus() == Booking.Status.ACTIVE)
                .noneMatch(b -> b.getTimeWindow().overlapsWith(candidate));
    }

    private String normalizeAndValidatePlate(String rawPlate) {
        if (rawPlate == null || rawPlate.isBlank()) {
            throw new InvalidVehicleNumberException("Vehicle number cannot be blank.");
        }
        String normalized = rawPlate.strip().toUpperCase().replaceAll("\\s+", "");
        if (!PLATE_PATTERN.matcher(normalized).matches()) {
            throw new InvalidVehicleNumberException(
                    "Invalid vehicle plate format: '" + rawPlate + "'. Expected format e.g. TN01AB1234.");
        }
        return normalized;
    }
}