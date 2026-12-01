package com.hcltech.streams;

import java.util.List;

public record Order(String orderId, String customerName, String status, List<OrderItem> items) {
    public double totalAmount() {
        return items.stream().mapToDouble(OrderItem::lineTotal).sum();
    }

    public int totalUnits() {
        return items.stream().mapToInt(OrderItem::quantity).sum();
    }
}