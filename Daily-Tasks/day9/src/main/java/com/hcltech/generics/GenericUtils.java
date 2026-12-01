package com.hcltech.generics;

import java.util.List;

public final class GenericUtils {
    private GenericUtils() {}

    public static <T extends Comparable<T>> T max(List<T> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("List must not be null or empty");
        }
        T currentMax = items.get(0);
        for (T item : items) {
            if (item.compareTo(currentMax) > 0) {
                currentMax = item;
            }
        }
        return currentMax;
    }

    public static double sumNumbers(List<? extends Number> numbers) {
        double total = 0.0;
        for (Number num : numbers) {
            total += num.doubleValue();
        }
        return total;
    }

    public static void addDefaultIds(List<? super Integer> destination, int count) {
        for (int i = 1; i <= count; i++) {
            destination.add(100 + i);
        }
    }
}