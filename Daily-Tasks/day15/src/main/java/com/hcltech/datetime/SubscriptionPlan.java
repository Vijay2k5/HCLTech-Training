package com.hcltech.datetime;

import java.time.Period;

public enum SubscriptionPlan {
    MONTHLY(Period.ofMonths(1), 3, 499.00),
    QUARTERLY(Period.ofMonths(3), 5, 1299.00),
    ANNUAL(Period.ofYears(1), 10, 4499.00);

    private final Period billingCycle;
    private final int graceDays;
    private final double priceInr;

    SubscriptionPlan(Period billingCycle, int graceDays, double priceInr) {
        this.billingCycle = billingCycle;
        this.graceDays = graceDays;
        this.priceInr = priceInr;
    }

    public Period getBillingCycle() { return billingCycle; }
    public int getGraceDays() { return graceDays; }
    public double getPriceInr() { return priceInr; }
}