package com.hcltech.datetime;

import java.time.LocalDate;
import java.time.ZonedDateTime;

public record Subscription(
        String subscriptionId,
        String userEmail,
        SubscriptionPlan plan,
        LocalDate startDate,
        ZonedDateTime activatedAtIst,
        String promoCode // nullable internally, exposed safely via Optional if needed
) {
    public LocalDate expiryDate() {
        return startDate.plus(plan.getBillingCycle());
    }

    public LocalDate graceDeadline() {
        return expiryDate().plusDays(plan.getGraceDays());
    }
}