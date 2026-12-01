package com.hcltech.generics;

public class TrackedResource implements AutoCloseable {
    private final String name;

    public TrackedResource(String name) {
        this.name = name;
        System.out.println("[OPEN]  Resource acquired: " + name);
    }

    public void use() {
        System.out.println("[USE]   Working with: " + name);
    }

    @Override
    public void close() {
        // Closes in reverse order of declaration (LIFO)
        System.out.println("[CLOSE] Resource released: " + name);
    }
}