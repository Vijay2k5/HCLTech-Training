package com.hcltech.streams;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class SalesAnalytics {

    public static void main(String[] args) {
        List<Order> orders = generateSampleOrders(1_000);
        System.out.println("Loaded Orders: " + orders.size());

        // 1. Revenue by category (flatMap + Collectors.groupingBy + summingDouble)
        Map<String, Double> revenueByCategory = orders.stream()
                .flatMap(order -> order.items().stream())
                .collect(Collectors.groupingBy(
                        OrderItem::category,
                        Collectors.summingDouble(OrderItem::lineTotal)
                ));

        System.out.println("\n1. Revenue by Category:");
        revenueByCategory.forEach((cat, rev) ->
                System.out.printf("   %-14s : Rs. %,.2f%n", cat, rev));

        // 2. Top 3 customers by total spend
        List<Map.Entry<String, Double>> top3Customers = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::customerName,
                        Collectors.summingDouble(Order::totalAmount)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(3)
                .toList();

        System.out.println("\n2. Top 3 Customers:");
        top3Customers.forEach(entry ->
                System.out.printf("   %-12s : Rs. %,.2f%n", entry.getKey(), entry.getValue()));

        // 3. Orders partitioned by status (DELIVERED vs non-DELIVERED)
        Map<Boolean, Long> partitionedByDelivered = orders.stream()
                .collect(Collectors.partitioningBy(
                        order -> "DELIVERED".equals(order.status()),
                        Collectors.counting()
                ));

        System.out.println("\n3. Orders Partitioned by Delivery Status:");
        System.out.println("   Delivered     : " + partitionedByDelivered.get(true));
        System.out.println("   Non-Delivered : " + partitionedByDelivered.get(false));

        // 4. Average basket size (both monetary value and unit count via summarizingDouble)
        DoubleSummaryStatistics valueStats = orders.stream()
                .collect(Collectors.summarizingDouble(Order::totalAmount));
        double avgUnitsPerOrder = orders.stream()
                .collect(Collectors.averagingInt(Order::totalUnits));

        System.out.println("\n4. Basket Size Metrics:");
        System.out.printf("   Avg Order Value : Rs. %,.2f (Min: Rs. %,.2f, Max: Rs. %,.2f)%n",
                valueStats.getAverage(), valueStats.getMin(), valueStats.getMax());
        System.out.printf("   Avg Basket Units: %.2f items/order%n", avgUnitsPerOrder);

        // 5. Comma-joined sorted distinct product list
        String productCatalogCsv = orders.stream()
                .flatMap(order -> order.items().stream())
                .map(OrderItem::productName)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));

        System.out.println("\n5. Distinct Products Sold:");
        System.out.println("   " + productCatalogCsv);

        // 6. Sequential vs Parallel stream timing for a CPU-heavy transformation
        benchmarkSequentialVsParallel(orders);
    }

    private static void benchmarkSequentialVsParallel(List<Order> orders) {
        // Warm-up JIT
        orders.stream().mapToDouble(SalesAnalytics::heavyRiskScore).sum();
        orders.parallelStream().mapToDouble(SalesAnalytics::heavyRiskScore).sum();

        long startSeq = System.nanoTime();
        double seqSum = orders.stream()
                .mapToDouble(SalesAnalytics::heavyRiskScore)
                .sum();
        long seqMs = (System.nanoTime() - startSeq) / 1_000_000;

        long startPar = System.nanoTime();
        double parSum = orders.parallelStream()
                .mapToDouble(SalesAnalytics::heavyRiskScore)
                .sum();
        long parMs = (System.nanoTime() - startPar) / 1_000_000;

        System.out.println("\n6. Sequential vs Parallel Stream (CPU-Heavy Map on 1,000 Orders):");
        System.out.printf("   Sequential : %d ms (checksum=%.2f)%n", seqMs, seqSum);
        System.out.printf("   Parallel   : %d ms (checksum=%.2f)%n", parMs, parSum);
    }

    // Stateless, CPU-bound math simulation (safe for parallelStream)
    private static double heavyRiskScore(Order order) {
        double score = order.totalAmount();
        for (int i = 1; i <= 5_000; i++) {
            score = Math.sin(score) + Math.sqrt(i + order.totalUnits());
        }
        return score;
    }

    private static List<Order> generateSampleOrders(int count) {
        Random random = new Random(42); // Deterministic seed
        String[] customers = {"Aarav", "Bhavya", "Charan", "Diya", "Eshan", "Farah", "Gokul", "Harini"};
        String[] statuses = {"DELIVERED", "DELIVERED", "DELIVERED", "SHIPPED", "CANCELLED"};
        List<OrderItem> samplePool = List.of(
                new OrderItem("Laptop Stand", "ACCESSORIES", 1499.0, 1),
                new OrderItem("Wireless Mouse", "ELECTRONICS", 899.0, 2),
                new OrderItem("Standing Desk", "FURNITURE", 18500.0, 1),
                new OrderItem("Mechanical Keyboard", "ELECTRONICS", 3499.0, 1),
                new OrderItem("Coffee Mug", "LIFESTYLE", 399.0, 3),
                new OrderItem("USB-C Cable", "ACCESSORIES", 499.0, 2),
                new OrderItem("Desk Lamp", "FURNITURE", 1299.0, 1)
        );

        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> {
                    int itemCount = 1 + random.nextInt(4);
                    List<OrderItem> basket = IntStream.range(0, itemCount)
                            .mapToObj(j -> samplePool.get(random.nextInt(samplePool.size())))
                            .toList();
                    return new Order(
                            "ORD-" + String.format("%04d", i),
                            customers[random.nextInt(customers.length)],
                            statuses[random.nextInt(statuses.length)],
                            basket
                    );
                })
                .toList();
    }
}