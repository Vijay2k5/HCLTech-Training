package com.hcltech.modernjava;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ModernJavaLab {

    public static void main(String[] args) {
        // 1. Immutable collections (List.of, Set.of, Map.of) + var
        var shapes = List.of(
                new Circle(5.0),
                new Rectangle(4.0, 4.0),
                new Rectangle(6.0, 3.5),
                new Triangle(8.0, 4.5)
        );
        var ratePerSqUnit = Map.of(
                "Circle", 120.0,
                "Rectangle", 95.0,
                "Triangle", 80.0
        );
        var supportedCurrencies = Set.of("INR", "USD", "EUR");

        System.out.println("=== 1. Sealed Shape Hierarchy & Exhaustive Pattern-Matching Switch ===");
        double totalFabricationCost = 0.0;
        for (Shape shape : shapes) {
            double area = calculateArea(shape);
            String category = classifyShape(shape);
            double cost = area * ratePerSqUnit.getOrDefault(shape.getClass().getSimpleName(), 100.0);
            totalFabricationCost += cost;

            System.out.printf("  %-26s | Type: %-18s | Area: %7.2f sq.u | Cost: INR %8.2f%n",
                    shape.label(), category, area, cost);
        }

        // 2. Clean user input with String.strip(), isBlank(), lines(), repeat()
        System.out.println("\n=== 2. Modern String APIs (strip, isBlank, lines, repeat) ===");
        String rawCustomerInput = "   \u2003  Vijay.  \t\n   \n  Chennai, TN  \n";
        String cleanedCustomer = cleanUserInput(rawCustomerInput);
        System.out.println("Cleaned Customer Details: " + cleanedCustomer);
        System.out.println("Supported Currencies    : " + supportedCurrencies);

        // 3. Text Block Invoice Email Template
        System.out.println("\n=== 3. Invoice Email Template (Text Block) ===");
        String invoiceEmail = buildInvoiceEmail(
                "INV-2026-089",
                cleanedCustomer,
                shapes.size(),
                totalFabricationCost
        );
        System.out.println(invoiceEmail);

        // 4. Immutability Verification (UnsupportedOperationException on List.of / Map.of)
        System.out.println("=== 4. Immutable Collection Mutation Check ===");
        try {
            shapes.add(new Circle(2.0));
        } catch (UnsupportedOperationException e) {
            System.out.println("Caught expected exception on List.of().add(): " + e.getClass().getSimpleName());
        }

        try {
            ratePerSqUnit.put("Hexagon", 150.0);
        } catch (UnsupportedOperationException e) {
            System.out.println("Caught expected exception on Map.of().put(): " + e.getClass().getSimpleName());
        }
    }

    // Exhaustive switch expression with Java 21 Record Patterns (no default branch needed!)
    public static double calculateArea(Shape shape) {
        return switch (shape) {
            case Circle(double r) -> Math.PI * r * r;
            case Rectangle(double w, double h) -> w * h;
            case Triangle(double b, double h) -> 0.5 * b * h;
        };
    }

    // Pattern matching switch with guarded 'when' clauses
    public static String classifyShape(Shape shape) {
        return switch (shape) {
            case Rectangle r when r.isSquare() -> "Equilateral Square";
            case Rectangle r -> "Standard Rectangle";
            case Circle c when c.radius() >= 5.0 -> "Large Circle";
            case Circle c -> "Compact Circle";
            case Triangle t -> "Planar Triangle";
        };
    }

    // Uses String.lines(), String.strip(), and String.isBlank()
    public static String cleanUserInput(String rawInput) {
        if (rawInput == null || rawInput.isBlank()) {
            return "Guest Customer";
        }
        return rawInput.lines()
                .map(String::strip) // Handles Unicode whitespace better than trim()
                .filter(line -> !line.isBlank())
                .collect(Collectors.joining(" | "));
    }

    // Uses Java Text Block (""" ... """) and String.repeat()
    public static String buildInvoiceEmail(String invoiceNo, String customerInfo, int itemCount, double subtotal) {
        double gst = subtotal * 0.18;
        double grandTotal = subtotal + gst;
        String divider = "-".repeat(52);

        return """
                Subject: Tax Invoice %s — Precision Shapes Ltd.
                %s
                Dear %s,

                Thank you for your custom fabrication order dated %s.
                Here is your billing summary:

                  • Total Custom Shapes : %d
                  • Subtotal            : INR %,.2f
                  • GST (18%%)           : INR %,.2f
                  • Grand Total Payable : INR %,.2f

                %s
                Regards,
                Billing & Fulfillment Team
                """.formatted(
                invoiceNo,
                divider,
                customerInfo,
                LocalDate.now(),
                itemCount,
                subtotal,
                gst,
                grandTotal,
                divider
        );
    }
}