package com.hcltech.modernjava;

public record Circle(double radius) implements Shape {
    public Circle {
        if (radius <= 0) {
            throw new IllegalArgumentException("Circle radius must be positive: " + radius);
        }
    }

    @Override
    public String label() {
        return String.format("Circle(r=%.2f)", radius);
    }
}