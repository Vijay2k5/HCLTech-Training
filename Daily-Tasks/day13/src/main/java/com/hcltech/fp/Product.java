package com.hcltech.fp;

public class Product {
    private final String id;
    private final String name;
    private final String category;
    private final double price;
    private final boolean inStock;

    public Product(String id, String name, String category, double price, boolean inStock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.inStock = inStock;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public boolean isInStock() { return inStock; }

    public Product withDiscountedPrice(double newPrice) {
        return new Product(this.id, this.name, this.category, newPrice, this.inStock);
    }

    public String toDisplayLabel() {
        return String.format("[%s] %-22s | %-12s | Rs. %8.2f | %s",
                id, name, category, price, inStock ? "IN STOCK" : "OUT OF STOCK");
    }
}