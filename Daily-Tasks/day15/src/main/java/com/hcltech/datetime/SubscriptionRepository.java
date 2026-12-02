package com.hcltech.datetime;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class SubscriptionRepository {
    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    private final Map<String, Subscription> store = new LinkedHashMap<>();

    public SubscriptionRepository() {
        LocalDate today = LocalDate.now(IST_ZONE);

        save(new Subscription(
                "SUB-101", "arjun@example.com", SubscriptionPlan.ANNUAL,
                today.minusMonths(10), ZonedDateTime.now(IST_ZONE).minusMonths(10), "WELCOME10"
        ));
        save(new Subscription(
                "SUB-102", "divya@example.com", SubscriptionPlan.MONTHLY,
                today.minusMonths(1).minusDays(1), ZonedDateTime.now(IST_ZONE).minusDays(31), null
        ));
        save(new Subscription(
                "SUB-103", "karthik@example.com", SubscriptionPlan.QUARTERLY,
                today.minusMonths(4), ZonedDateTime.now(IST_ZONE).minusMonths(4), "CORP20"
        ));
    }

    public void save(Subscription sub) {
        store.put(sub.subscriptionId(), sub);
    }

    // Never returns null; wraps lookup in Optional.ofNullable
    public Optional<Subscription> findById(String subscriptionId) {
        if (subscriptionId == null || subscriptionId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(store.get(subscriptionId.trim().toUpperCase()));
    }

    public Optional<Subscription> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return store.values().stream()
                .filter(s -> s.userEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
    }
}