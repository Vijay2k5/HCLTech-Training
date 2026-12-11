package com.hcltech.aivalidation;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class StreamValidationLab {

    public static void main(String[] args) {
        // Known Ground-Truth Dataset (5 orders)
        List<OrderRecord> testOrders = List.of(
                new OrderRecord("O1", "Aarav",  "ELECTRONICS", "DELIVERED", new BigDecimal("10000.00")),
                new OrderRecord("O2", "Aarav",  "ELECTRONICS", "DELIVERED", new BigDecimal("5000.00")),
                new OrderRecord("O3", "Bhavya", "FURNITURE",   "DELIVERED", new BigDecimal("12000.00")),
                new OrderRecord("O4", "Charan", "FURNITURE",   "CANCELLED", new BigDecimal("8000.00")),
                new OrderRecord("O5", "Divya",  "BOOKS",       "SHIPPED",   new BigDecimal("1500.00"))
        );

        System.out.println("=== Day 23: Validated Java Stream Pipelines ===\n");

        // Pipeline 1: Total DELIVERED revenue per category sorted alphabetically by category
        // Expected: {ELECTRONICS=15000.00, FURNITURE=12000.00}
        Map<String, BigDecimal> deliveredRevenueByCategory = computeDeliveredRevenueByCategory(testOrders);
        verify("Pipeline 1 (Delivered Revenue by Category)",
                Map.of("ELECTRONICS", new BigDecimal("15000.00"), "FURNITURE", new BigDecimal("12000.00")),
                deliveredRevenueByCategory);

        // Pipeline 2: Unique customer names with at least one DELIVERED order (sorted)
        // Expected: ["Aarav", "Bhavya"]
        List<String> activeCustomers = findDeliveredCustomersSorted(testOrders);
        verify("Pipeline 2 (Distinct Delivered Customers)",
                List.of("Aarav", "Bhavya"),
                activeCustomers);

        // Pipeline 3: Customer -> Latest/Highest Order Amount map (handling duplicate customer keys safely)
        // Expected: {Aarav=10000.00, Bhavya=12000.00, Charan=8000.00, Divya=1500.00}
        Map<String, BigDecimal> maxOrderPerCustomer = findMaxOrderAmountByCustomer(testOrders);
        verify("Pipeline 3 (Max Order per Customer)",
                Map.of(
                        "Aarav", new BigDecimal("10000.00"),
                        "Bhavya", new BigDecimal("12000.00"),
                        "Charan", new BigDecimal("8000.00"),
                        "Divya", new BigDecimal("1500.00")
                ),
                maxOrderPerCustomer);
    }

    // Corrected Pipeline 1: Stateless BigDecimal reduction in TreeMap (no external list/map mutation)
    public static Map<String, BigDecimal> computeDeliveredRevenueByCategory(List<OrderRecord> orders) {
        return orders.stream()
                .filter(o -> "DELIVERED".equals(o.status()))
                .collect(Collectors.groupingBy(
                        OrderRecord::category,
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, OrderRecord::amount, BigDecimal::add)
                ));
    }

    // Corrected Pipeline 2: Pure stream pipeline using distinct() + sorted() instead of forEach side-effects
    public static List<String> findDeliveredCustomersSorted(List<OrderRecord> orders) {
        return orders.stream()
                .filter(o -> "DELIVERED".equals(o.status()))
                .map(OrderRecord::customerName)
                .distinct()
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    // Corrected Pipeline 3: Collectors.toMap with binary merge function to prevent IllegalStateException
    public static Map<String, BigDecimal> findMaxOrderAmountByCustomer(List<OrderRecord> orders) {
        return orders.stream()
                .collect(Collectors.toMap(
                        OrderRecord::customerName,
                        OrderRecord::amount,
                        BigDecimal::max,
                        TreeMap::new
                ));
    }

    private static <T> void verify(String label, T expected, T actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(label + " FAILED! Expected=" + expected + ", Actual=" + actual);
        }
        System.out.println("[PASS] " + label + "\n       Output: " + actual);
    }
}