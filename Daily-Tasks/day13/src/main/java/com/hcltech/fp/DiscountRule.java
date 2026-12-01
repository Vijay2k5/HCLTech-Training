package com.hcltech.fp;

@FunctionalInterface
public interface DiscountRule {
    double apply(double originalPrice);

    default DiscountRule andThenApply(DiscountRule next) {
        return price -> next.apply(this.apply(price));
    }
}