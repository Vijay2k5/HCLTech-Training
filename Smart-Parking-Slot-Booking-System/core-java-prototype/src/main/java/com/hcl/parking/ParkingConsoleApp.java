package com.hcl.parking;

import com.hcl.parking.exception.InvalidVehicleNumberException;
import com.hcl.parking.exception.SlotUnavailableException;
import com.hcl.parking.model.BikeSlot;
import com.hcl.parking.model.Booking;
import com.hcl.parking.model.CarSlot;
import com.hcl.parking.model.EvSlot;
import com.hcl.parking.model.ParkingSlot;
import com.hcl.parking.model.SlotType;
import com.hcl.parking.model.TimeWindow;
import com.hcl.parking.repository.InMemoryRepository;
import com.hcl.parking.service.ParkingManagerService;
import com.hcl.parking.strategy.FlatRatePricingStrategy;
import com.hcl.parking.strategy.HourlyPricingStrategy;
import com.hcl.parking.util.ParkingConstants;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ParkingConsoleApp {

    public static void main(String[] args) {
        ParkingManagerService service = new ParkingManagerService(
                new InMemoryRepository<>(),
                new InMemoryRepository<>(),
                new HourlyPricingStrategy()
        );
        seedInitialSlots(service);

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = scanner.nextLine().strip();

                try {
                    switch (choice) {
                        case "1" -> handleCheckAvailability(scanner, service);
                        case "2" -> handleBookSlot(scanner, service);
                        case "3" -> handleGateEntry(scanner, service);
                        case "4" -> handleGateExit(scanner, service);
                        case "5" -> handleSwitchPricing(scanner, service);
                        case "6" -> service.getAllBookings().forEach(System.out::println);
                        case "0" -> {
                            running = false;
                            System.out.println("Exiting Smart Parking Console. Goodbye!");
                        }
                        default -> System.out.println("Invalid option. Please select 0-6.");
                    }
                } catch (SlotUnavailableException e) {
                    System.out.println("[BOOKING/GATE ERROR] " + e.getMessage());
                } catch (InvalidVehicleNumberException | IllegalArgumentException | DateTimeParseException e) {
                    System.out.println("[INPUT VALIDATION ERROR] " + e.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== JFS-23 SMART PARKING SLOT BOOKING SYSTEM ===");
        System.out.println("1. Check Available Slots by Type & Time Window");
        System.out.println("2. Book a Parking Slot (Flow 1)");
        System.out.println("3. Record Vehicle Gate Entry (Flow 2A)");
        System.out.println("4. Record Vehicle Gate Exit & Calculate Fee (Flow 2B)");
        System.out.println("5. Switch Pricing Strategy (Hourly / Flat Rate)");
        System.out.println("6. View All Bookings");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    private static void handleCheckAvailability(Scanner scanner, ParkingManagerService service) {
        SlotType type = readSlotType(scanner);
        TimeWindow window = readTimeWindow(scanner);

        List<ParkingSlot> available = service.getAvailableSlots(type, window);
        if (available.isEmpty()) {
            System.out.println("No slots available for " + type + " in the selected window.");
        } else {
            System.out.println("Available Slots (Sorted by Rate):");
            available.forEach(System.out::println);
        }
    }

    private static void handleBookSlot(Scanner scanner, ParkingManagerService service) throws SlotUnavailableException {
        System.out.print("Enter Slot ID (e.g., C-101, EV-301): ");
        String slotId = scanner.nextLine().strip().toUpperCase();

        System.out.print("Enter Vehicle Plate (e.g., TN01AB1234): ");
        String plate = scanner.nextLine();

        TimeWindow window = readTimeWindow(scanner);
        Booking booking = service.bookSlot(slotId, plate, window);
        System.out.println("Booking Confirmed! Details:\n" + booking);
    }

    private static void handleGateEntry(Scanner scanner, ParkingManagerService service) throws SlotUnavailableException {
        System.out.print("Enter Booking ID (e.g., BK-XXXXXX): ");
        String bookingId = scanner.nextLine().strip().toUpperCase();

        LocalDateTime entryTime = readDateTime(scanner, "Enter Actual Entry Time (yyyy-MM-dd HH:mm): ");
        Booking updated = service.recordEntry(bookingId, entryTime);
        System.out.println("Gate Entry Recorded! Slot " + updated.getSlotId() + " is now OCCUPIED.");
    }

    private static void handleGateExit(Scanner scanner, ParkingManagerService service) throws SlotUnavailableException {
        System.out.print("Enter Booking ID: ");
        String bookingId = scanner.nextLine().strip().toUpperCase();

        LocalDateTime exitTime = readDateTime(scanner, "Enter Actual Exit Time (yyyy-MM-dd HH:mm): ");
        Booking completed = service.recordExit(bookingId, exitTime);
        System.out.printf("Gate Exit Recorded! Total Fee Paid (incl. any overstay): ₹%s%n",
                completed.getFinalAmountPaid());
    }

    private static void handleSwitchPricing(Scanner scanner, ParkingManagerService service) {
        System.out.print("Select Strategy (1 = Hourly + Overstay Penalty, 2 = Flat 8-Hr Rate): ");
        String opt = scanner.nextLine().strip();
        if ("2".equals(opt)) {
            service.setPricingStrategy(new FlatRatePricingStrategy());
            System.out.println("Switched to FlatRatePricingStrategy.");
        } else {
            service.setPricingStrategy(new HourlyPricingStrategy());
            System.out.println("Switched to HourlyPricingStrategy.");
        }
    }

    private static SlotType readSlotType(Scanner scanner) {
        System.out.print("Enter Slot Type (CAR / BIKE / EV): ");
        return SlotType.valueOf(scanner.nextLine().strip().toUpperCase());
    }

    private static TimeWindow readTimeWindow(Scanner scanner) {
        LocalDateTime start = readDateTime(scanner, "Enter Start Time (yyyy-MM-dd HH:mm): ");
        LocalDateTime end = readDateTime(scanner, "Enter End Time   (yyyy-MM-dd HH:mm): ");
        return new TimeWindow(start, end);
    }

    private static LocalDateTime readDateTime(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return LocalDateTime.parse(scanner.nextLine().strip(), ParkingConstants.DATE_TIME_FORMATTER);
    }

    private static void seedInitialSlots(ParkingManagerService service) {
        service.registerSlot(new CarSlot("C-101", "Central Plaza Lot", new BigDecimal("50.00")));
        service.registerSlot(new CarSlot("C-102", "Central Plaza Lot", new BigDecimal("60.00")));
        service.registerSlot(new BikeSlot("B-201", "Central Plaza Lot", new BigDecimal("20.00")));
        service.registerSlot(new EvSlot("EV-301", "Central Plaza Lot", new BigDecimal("70.00"), true));
        service.registerSlot(new EvSlot("EV-302", "Central Plaza Lot", new BigDecimal("70.00"), false));
    }
}