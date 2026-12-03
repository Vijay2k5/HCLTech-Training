package com.hcltech.concurrency;

public class SupplierClient {

    public SupplierQuote fetchFromVendorA(String sku) {
        simulateNetworkDelay(1200); // 1.2s
        return new SupplierQuote("Vendor-Alpha", sku, 14_499.00, true);
    }

    public SupplierQuote fetchFromVendorB(String sku, boolean simulateFailure) {
        simulateNetworkDelay(1800); // 1.8s (slowest supplier)
        if (simulateFailure) {
            throw new RuntimeException("503 Service Unavailable from Vendor-Beta");
        }
        return new SupplierQuote("Vendor-Beta", sku, 13_999.00, true);
    }

    public SupplierQuote fetchFromVendorC(String sku) {
        simulateNetworkDelay(1400); // 1.4s
        return new SupplierQuote("Vendor-Gamma", sku, 14_250.00, true);
    }

    private void simulateNetworkDelay(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Supplier call interrupted", e);
        }
    }
}