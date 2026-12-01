package com.hcltech.a1.model;

import com.hcltech.a1.exception.ValidationException;

public class Item extends BaseEntity<String> implements Comparable<Item> {
    private final String name;
    private final String category;
    private boolean available;

    public Item(String id, String name, String category) {
        super(id);
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name must not be blank");
        }
        this.name = name.trim();
        this.category = (category == null || category.isBlank()) ? "GENERAL" : category.trim().toUpperCase();
        this.available = true;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String describe() {
        return String.format("[%s] %s (%s) -> %s", getId(), name, category, available ? "AVAILABLE" : "ALLOCATED");
    }

    @Override
    public int compareTo(Item other) {
        return this.name.compareToIgnoreCase(other.name);
    }
}