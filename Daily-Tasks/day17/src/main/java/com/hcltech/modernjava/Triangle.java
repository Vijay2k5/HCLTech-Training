package com.hcltech.modernjava;

public record Triangle(double base, double height) implements Shape {
    public Triangle {
        if (base <= 0 || height <= 0) {
            throw new IllegalArgumentException("Triangle base and height must be positive");
        }
    }

    @Override
    public String label() {
        return String.format("Triangle(b=%.2f, h=%.2f)", base, height);
    }
}