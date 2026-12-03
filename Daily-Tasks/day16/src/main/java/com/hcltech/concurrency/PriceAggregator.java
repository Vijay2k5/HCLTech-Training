package com.hcltech.concurrency;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

public class PriceAggregator {

    private final SupplierClient client;

    public PriceAggregator(SupplierClient client) {
        this.client = client;
    }

    public static void main(String[] args) throws Exception {
        String sku = "LAPTOP-PRO-16";
        PriceAggregator aggregator = new PriceAggregator(new SupplierClient());

        System.out.println("=== Price Aggregator Benchmark for SKU: " + sku + " ===\n");

        // 1. Sequential Execution (~1.2s + 1.8s + 1.4s = ~4.4s)
        long t1 = System.nanoTime();
        Optional<SupplierQuote> seqBest = aggregator.findBestPriceSequential(sku);
        long seqMs = (System.nanoTime() - t1) / 1_000_000;
        System.out.printf("1. Sequential         -> Best: %-12s (Rs. %,.2f) | Time: %d ms%n",
                seqBest.map(SupplierQuote::supplierName).orElse("NONE"),
                seqBest.map(SupplierQuote::priceInr).orElse(0.0),
                seqMs);

        // 2. ExecutorService + Callable + Future (~max(1.2s, 1.8s, 1.4s) = ~1.8s)
        long t2 = System.nanoTime();
        Optional<SupplierQuote> execBest = aggregator.findBestPriceWithExecutor(sku);
        long execMs = (System.nanoTime() - t2) / 1_000_000;
        System.out.printf("2. ExecutorService    -> Best: %-12s (Rs. %,.2f) | Time: %d ms%n",
                execBest.map(SupplierQuote::supplierName).orElse("NONE"),
                execBest.map(SupplierQuote::priceInr).orElse(0.0),
                execMs);

        // 3. CompletableFuture.allOf + thenApply (~1.8s, non-blocking pipeline)
        long t3 = System.nanoTime();
        Optional<SupplierQuote> cfBest = aggregator.findBestPriceAsync(sku, false);
        long cfMs = (System.nanoTime() - t3) / 1_000_000;
        System.out.printf("3. CompletableFuture  -> Best: %-12s (Rs. %,.2f) | Time: %d ms%n",
                cfBest.map(SupplierQuote::supplierName).orElse("NONE"),
                cfBest.map(SupplierQuote::priceInr).orElse(0.0),
                cfMs);

        // 4. Fault-Tolerant CompletableFuture with exceptionally() when Vendor-Beta crashes
        System.out.println("\n--- Fault-Tolerance Test (Vendor-Beta Simulating 503 Error) ---");
        long t4 = System.nanoTime();
        Optional<SupplierQuote> resilientBest = aggregator.findBestPriceAsync(sku, true);
        long resilientMs = (System.nanoTime() - t4) / 1_000_000;
        System.out.printf("4. Async + Fallback   -> Best: %-12s (Rs. %,.2f) | Time: %d ms%n",
                resilientBest.map(SupplierQuote::supplierName).orElse("NONE"),
                resilientBest.map(SupplierQuote::priceInr).orElse(0.0),
                resilientMs);

        // 5. Bonus: Chaining two dependent/independent stages with thenCombine
        System.out.println("\n--- thenCombine Demo (Best Quote + 18% GST Calculation) ---");
        String finalSummary = aggregator.quoteWithTaxAsync(sku).join();
        System.out.println(finalSummary);
    }

    // Approach 1: Sequential blocking calls
    public Optional<SupplierQuote> findBestPriceSequential(String sku) {
        List<SupplierQuote> quotes = List.of(
                client.fetchFromVendorA(sku),
                client.fetchFromVendorB(sku, false),
                client.fetchFromVendorC(sku)
        );
        return pickLowestAvailable(quotes);
    }

    // Approach 2: Fixed Thread Pool with Callable & Future.get()
    public Optional<SupplierQuote> findBestPriceWithExecutor(String sku)
            throws InterruptedException, ExecutionException {
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {
            Callable<SupplierQuote> taskA = () -> client.fetchFromVendorA(sku);
            Callable<SupplierQuote> taskB = () -> client.fetchFromVendorB(sku, false);
            Callable<SupplierQuote> taskC = () -> client.fetchFromVendorC(sku);

            Future<SupplierQuote> futureA = executor.submit(taskA);
            Future<SupplierQuote> futureB = executor.submit(taskB);
            Future<SupplierQuote> futureC = executor.submit(taskC);

            // Future.get() blocks until each task completes
            List<SupplierQuote> quotes = List.of(futureA.get(), futureB.get(), futureC.get());
            return pickLowestAvailable(quotes);
        }
    }

    // Approach 3 & 4: CompletableFuture.allOf + exceptionally() + thenApply()
    public Optional<SupplierQuote> findBestPriceAsync(String sku, boolean failVendorB) {
        try (ExecutorService ioPool = Executors.newFixedThreadPool(3)) {
            CompletableFuture<SupplierQuote> cfA = CompletableFuture
                    .supplyAsync(() -> client.fetchFromVendorA(sku), ioPool)
                    .exceptionally(ex -> SupplierQuote.fallback("Vendor-Alpha", sku, ex));

            CompletableFuture<SupplierQuote> cfB = CompletableFuture
                    .supplyAsync(() -> client.fetchFromVendorB(sku, failVendorB), ioPool)
                    .exceptionally(ex -> SupplierQuote.fallback("Vendor-Beta", sku, ex));

            CompletableFuture<SupplierQuote> cfC = CompletableFuture
                    .supplyAsync(() -> client.fetchFromVendorC(sku), ioPool)
                    .exceptionally(ex -> SupplierQuote.fallback("Vendor-Gamma", sku, ex));

            CompletableFuture<Void> allDone = CompletableFuture.allOf(cfA, cfB, cfC);

            return allDone
                    .thenApply(ignored -> Stream.of(cfA.join(), cfB.join(), cfC.join()).toList())
                    .thenApply(this::pickLowestAvailable)
                    .join();
        }
    }

    // Demonstrates thenCombine to merge two async futures
    public CompletableFuture<String> quoteWithTaxAsync(String sku) {
        CompletableFuture<SupplierQuote> quoteFuture =
                CompletableFuture.supplyAsync(() -> client.fetchFromVendorA(sku));
        CompletableFuture<Double> taxRateFuture =
                CompletableFuture.supplyAsync(() -> 0.18);

        return quoteFuture.thenCombine(taxRateFuture, (quote, gst) -> {
            double total = quote.priceInr() * (1 + gst);
            return String.format("%s quote Rs. %,.2f + %.0f%% GST = Rs. %,.2f",
                    quote.supplierName(), quote.priceInr(), gst * 100, total);
        });
    }

    private Optional<SupplierQuote> pickLowestAvailable(List<SupplierQuote> quotes) {
        return quotes.stream()
                .filter(SupplierQuote::available)
                .min(Comparator.comparingDouble(SupplierQuote::priceInr));
    }
}