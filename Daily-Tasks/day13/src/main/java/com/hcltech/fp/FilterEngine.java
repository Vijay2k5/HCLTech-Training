package com.hcltech.fp;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class FilterEngine {

    public static void main(String[] args) {
        List<Product> catalog = List.of(
                new Product("P01", "Mechanical Keyboard", "ELECTRONICS", 3500.00, true),
                new Product("P02", "USB-C Dock", "ELECTRONICS", 2200.00, false),
                new Product("P03", "Ergonomic Chair", "FURNITURE", 14500.00, true),
                new Product("P04", "4K Monitor", "ELECTRONICS", 24000.00, true),
                new Product("P05", "Desk Lamp", "FURNITURE", 1200.00, true),
                new Product("P06", "Noise-Cancel Headset", "ELECTRONICS", 8500.00, true)
        );

        // Effectively-final local variable captured inside lambda
        final double maxBudget = 10000.00;

        // 1. PREDICATES + COMPOSITION (.and(), .or(), .negate())
        Predicate<Product> isInStock = Product::isInStock; // Unbound instance method ref
        Predicate<Product> isElectronics = p -> "ELECTRONICS".equalsIgnoreCase(p.getCategory());
        Predicate<Product> isFurniture = p -> "FURNITURE".equalsIgnoreCase(p.getCategory());
        Predicate<Product> withinBudget = p -> p.getPrice() <= maxBudget;
        Predicate<Product> isPremium = FilterEngine::isPremiumPrice; // Static method ref

        // Composed rule: (Electronics OR Furniture) AND In-Stock AND Within Budget AND NOT Premium (>15k)
        Predicate<Product> eligibleDealsFilter = isElectronics.or(isFurniture)
                .and(isInStock)
                .and(withinBudget)
                .and(isPremium.negate());

        // 2. CUSTOM @FunctionalInterface + FUNCTION CHAINING (.andThen() / .compose())
        DiscountRule festive10PercentOff = price -> price * 0.90;
        DiscountRule flat200Coupon = price -> Math.max(0.0, price - 200.0);
        DiscountRule combinedDiscount = festive10PercentOff.andThenApply(flat200Coupon);

        Function<Product, Product> applyDiscount =
                p -> p.withDiscountedPrice(combinedDiscount.apply(p.getPrice()));
        Function<Product, String> formatLabel = Product::toDisplayLabel; // Unbound instance method ref
        Function<String, String> emphasizeHeader = text -> "DEAL -> " + text;

        // Function pipeline: applyDiscount -> formatLabel -> emphasizeHeader (via compose & andThen)
        Function<Product, String> fullTransformPipeline =
                emphasizeHeader.compose(formatLabel).compose(applyDiscount);

        // 3. CONSUMER COMPOSITION (.andThen())
        List<String> auditLog = new ArrayList<>();
        Consumer<String> recordAudit = auditLog::add;          // Bound instance method ref
        Consumer<String> printToConsole = System.out::println; // Bound instance method ref
        Consumer<String> combinedOutput = recordAudit.andThen(printToConsole);

        // 4. SUPPLIER (Lazy fallback when no product matches filter)
        Supplier<Product> fallbackProductSupplier =
                () -> new Product("P99", "Starter Voucher Pack", "GENERAL", 500.00, true);

        // Execute Filter Engine on standard catalog
        System.out.println("=== Eligible Festive Deals ===");
        List<String> dealLabels = runEngine(
                catalog,
                eligibleDealsFilter,
                fullTransformPipeline,
                combinedOutput,
                fallbackProductSupplier,
                ArrayList::new // Constructor method ref
        );

        System.out.println("\nAudit entries recorded: " + auditLog.size() + " | Output count: " + dealLabels.size());

        // Demonstrate Supplier fallback when filter matches nothing
        System.out.println("\n=== Fallback Demo (Impossible Filter) ===");
        Predicate<Product> impossibleFilter = p -> p.getPrice() < 10.0;
        runEngine(
                catalog,
                impossibleFilter,
                fullTransformPipeline,
                printToConsole,
                fallbackProductSupplier,
                ArrayList::new
        );
    }

    public static <C extends List<String>> C runEngine(
            List<Product> products,
            Predicate<Product> filter,
            Function<Product, String> transformer,
            Consumer<String> outputConsumer,
            Supplier<Product> fallbackSupplier,
            Supplier<C> collectionFactory) {

        C results = collectionFactory.get();

        for (Product product : products) {
            if (filter.test(product)) {
                String transformed = transformer.apply(product);
                results.add(transformed);
                outputConsumer.accept(transformed);
            }
        }

        if (results.isEmpty()) {
            Product fallback = fallbackSupplier.get();
            String transformedFallback = transformer.apply(fallback);
            results.add(transformedFallback);
            outputConsumer.accept(transformedFallback);
        }

        return results;
    }

    private static boolean isPremiumPrice(Product p) {
        return p.getPrice() > 15000.00;
    }
}