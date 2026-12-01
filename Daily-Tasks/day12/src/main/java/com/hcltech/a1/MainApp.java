package com.hcltech.a1;

import com.hcltech.a1.exception.DomainRuleException;
import com.hcltech.a1.exception.ValidationException;
import com.hcltech.a1.model.AccountHolder;
import com.hcltech.a1.model.Item;
import com.hcltech.a1.policy.StandardFeePolicy;
import com.hcltech.a1.repository.InMemoryRepository;
import com.hcltech.a1.service.CoreService;
import java.util.Scanner;

public class MainApp {
    public static void main(String[] args) {
        CoreService service = new CoreService(
                new InMemoryRepository<>(),
                new InMemoryRepository<>(),
                new StandardFeePolicy()
        );
        seed(service);

        try (Scanner scanner = new Scanner(System.in)) {
            int choice = 0;
            do {
                System.out.println("\n=== Assessment 1 Console Menu ===");
                System.out.println("1. Add Item   2. Add Holder   3. Allocate   4. Release   5. Reports   6. Exit");
                System.out.print("Select: ");

                try {
                    choice = Integer.parseInt(scanner.nextLine().trim());
                    switch (choice) {
                        case 1 -> {
                            System.out.print("ID, Name, Category: ");
                            String[] p = scanner.nextLine().split(",");
                            if (p.length < 3) throw new ValidationException("Enter 3 comma-separated values");
                            service.createItem(new Item(p[0].trim(), p[1].trim(), p[2].trim()));
                            System.out.println("Item saved.");
                        }
                        case 2 -> {
                            System.out.print("ID, Full Name, Priority(true/false): ");
                            String[] p = scanner.nextLine().split(",");
                            if (p.length < 3) throw new ValidationException("Enter 3 comma-separated values");
                            service.createHolder(new AccountHolder(p[0].trim(), p[1].trim(), Boolean.parseBoolean(p[2].trim())));
                            System.out.println("Holder saved.");
                        }
                        case 3 -> {
                            System.out.print("Item ID: ");
                            String itemId = scanner.nextLine().trim();
                            System.out.print("Holder ID: ");
                            String holderId = scanner.nextLine().trim();
                            service.allocateItem(itemId, holderId);
                            System.out.println("Allocation successful.");
                        }
                        case 4 -> {
                            System.out.print("Item ID: ");
                            String itemId = scanner.nextLine().trim();
                            System.out.print("Holder ID: ");
                            String holderId = scanner.nextLine().trim();
                            System.out.print("Duration units: ");
                            int units = Integer.parseInt(scanner.nextLine().trim());
                            double fee = service.releaseItem(itemId, holderId, units);
                            System.out.printf("Released. Applicable Fee: Rs. %.2f%n", fee);
                        }
                        case 5 -> {
                            System.out.println("Items (Sorted):");
                            service.getSortedItems().forEach(i -> System.out.println("  " + i.describe()));
                            System.out.println("Categories (Set): " + service.getCategories());
                            System.out.println("Waitlist (Queue): " + service.getWaitlist());
                            System.out.println("Audit Trail (List): " + service.getAuditTrail());
                        }
                        case 6 -> System.out.println("Done.");
                        default -> System.out.println("Enter 1 to 6.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("[INPUT ERROR] Numeric value expected.");
                } catch (DomainRuleException e) {
                    System.out.println("[RULE ERROR] " + e.getMessage());
                } catch (ValidationException e) {
                    System.out.println("[VALIDATION ERROR] " + e.getMessage());
                }
            } while (choice != 6);
        }
    }

    private static void seed(CoreService service) {
        service.createItem(new Item("I-101", "Alpha Resource", "CORE"));
        service.createItem(new Item("I-102", "Beta Resource", "ADVANCED"));
        service.createHolder(new AccountHolder("H-01", "Rohan", false));
        service.createHolder(new AccountHolder("H-02", "Meera", true));
    }
}