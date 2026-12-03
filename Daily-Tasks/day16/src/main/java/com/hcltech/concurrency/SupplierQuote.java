package com.hcltech.concurrency;

public record SupplierQuote(String supplierName, String productSku, double priceInr, boolean available) {
    public static SupplierQuote fallback(String supplierName, String productSku, Throwable cause) {
        System.err.println("[WARN] " + supplierName + " failed (" + cause.getMessage() + "). Using fallback.");
        return new SupplierQuote(supplierName, productSku, Double.POSITIVE_INFINITY, false);
    }
}