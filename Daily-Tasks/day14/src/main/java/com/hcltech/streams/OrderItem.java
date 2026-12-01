package com.hcltech.streams;

public record OrderItem(String productName, String category, double unitPrice, int quantity) {
    public double lineTotal() {
        return unitPrice * quantity;
    }
}