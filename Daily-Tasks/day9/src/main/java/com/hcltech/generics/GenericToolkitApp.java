package com.hcltech.generics;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class GenericToolkitApp {
    public static void main(String[] args) {
        // 1. Pair<K, V>
        Pair<String, Double> topProduct = new Pair<>("27-inch Monitor", 18500.00);
        System.out.println("1. Pair: " + topProduct);

        // 2. Bounded Box<T extends Number>
        Box<Integer> intBox = new Box<>(42);
        Box<Double> doubleBox = new Box<>(99.95);
        System.out.println("2. Boxes: " + intBox + ", " + doubleBox);

        // 3. Bounded <T extends Comparable<T>> max()
        List<String> names = List.of("Keyboard", "Monitor", "Mouse");
        List<Integer> scores = List.of(78, 95, 88);
        System.out.println("3. Max String: " + GenericUtils.max(names) + " | Max Integer: " + GenericUtils.max(scores));

        // 4. PECS Wildcards (? extends and ? super)
        List<Double> prices = List.of(3499.00, 1299.50, 18500.00, 899.00);
        System.out.println("4a. Producer (? extends Number) Sum: " + GenericUtils.sumNumbers(prices));

        List<Number> numberSink = new ArrayList<>();
        GenericUtils.addDefaultIds(numberSink, 3);
        System.out.println("4b. Consumer (? super Integer) IDs: " + numberSink);

        // 5. Reading products.csv with try-with-resources
        System.out.println("\n5. Reading products.csv via try-with-resources:");
        List<Pair<String, Double>> catalog = loadProductsFromCsv("products.csv");
        catalog.forEach(item -> System.out.println("   -> " + item));

        // 6. Custom AutoCloseable close order demonstration
        System.out.println("\n6. Custom AutoCloseable Close Order:");
        try (TrackedResource first = new TrackedResource("Connection-1");
             TrackedResource second = new TrackedResource("Stream-2")) {
            first.use();
            second.use();
        }
    }

    private static List<Pair<String, Double>> loadProductsFromCsv(String fileName) {
        List<Pair<String, Double>> products = new ArrayList<>();
        InputStream is = GenericToolkitApp.class.getClassLoader().getResourceAsStream(fileName);
        if (is == null) {
            throw new IllegalStateException("Missing resource file: " + fileName);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line = reader.readLine(); // Skip CSV header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",");
                String name = parts[1].trim();
                double price = Double.parseDouble(parts[2].trim());
                products.add(new Pair<>(name, price));
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to read CSV: " + fileName, e);
        }
        return products;
    }
}