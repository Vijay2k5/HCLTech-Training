package com.hcltech.modernjava;

public record Rectangle(double width, double height) implements Shape {
    public Rectangle {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Rectangle dimensions must be positive");
        }
    }

    public boolean isSquare() {
        return Double.compare(width, height) == 0;
    }

    @Override
    public String label() {
        return String.format("%s(%.2f x %.2f)", isSquare() ? "Square" : "Rectangle", width, height);
    }
}