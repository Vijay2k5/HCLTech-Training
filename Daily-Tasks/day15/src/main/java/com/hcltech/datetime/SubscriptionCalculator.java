package com.hcltech.datetime;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public class SubscriptionCalculator {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final ZoneId UTC = ZoneOffset.UTC;
    private static final DateTimeFormatter DISPLAY_FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss z");

    private final SubscriptionRepository repository;

    public SubscriptionCalculator(SubscriptionRepository repository) {
        this.repository = repository;
    }

    public static void main(String[] args) {
        SubscriptionRepository repo = new SubscriptionRepository();
        SubscriptionCalculator calculator = new SubscriptionCalculator(repo);

        // 1. Evaluate active, grace-period, and expired subscriptions
        calculator.printSubscriptionStatus("SUB-101"); // Active
        calculator.printSubscriptionStatus("SUB-102"); // Inside grace period
        calculator.printSubscriptionStatus("SUB-103"); // Expired beyond grace period

        // 2. Optional transformations (map, orElse, orElseGet)
        System.out.println("\n--- Optional Pipeline Checks ---");
        String promo1 = calculator.resolvePromoCode("SUB-101");
        String promo2 = calculator.resolvePromoCode("SUB-102"); // null promoCode handled cleanly
        System.out.println("SUB-101 Promo: " + promo1);
        System.out.println("SUB-102 Promo: " + promo2);

        // 3. IST <-> UTC Time-Zone Conversion & Exact Duration Countdown
        System.out.println("\n--- IST / UTC Conversion & Renewal Countdown ---");
        calculator.printTimeZoneAudit("SUB-101");

        // 4. Optional.orElseThrow with custom exception on missing ID
        System.out.println("\n--- Missing ID Lookup (orElseThrow) ---");
        try {
            calculator.printSubscriptionStatus("SUB-999");
        } catch (SubscriptionNotFoundException ex) {
            System.out.println("Caught expected exception: " + ex.getMessage());
        }
    }

    public void printSubscriptionStatus(String subscriptionId) {
        Subscription sub = repository.findById(subscriptionId)
                .orElseThrow(() -> new SubscriptionNotFoundException(
                        "No subscription found for ID: " + subscriptionId));

        LocalDate today = LocalDate.now(IST);
        LocalDate expiry = sub.expiryDate();
        LocalDate graceEnd = sub.graceDeadline();

        long daysRemaining = ChronoUnit.DAYS.between(today, expiry);
        String status;
        if (!today.isAfter(expiry)) {
            status = "ACTIVE (" + daysRemaining + " days remaining)";
        } else if (!today.isAfter(graceEnd)) {
            long graceLeft = ChronoUnit.DAYS.between(today, graceEnd);
            status = "IN GRACE PERIOD (" + graceLeft + " grace days left; expired " + Math.abs(daysRemaining) + " days ago)";
        } else {
            status = "EXPIRED (Grace period ended on " + graceEnd + ")";
        }

        System.out.printf("[%s] Plan: %-9s | Start: %s | Expiry: %s | Grace End: %s | Status: %s%n",
                sub.subscriptionId(), sub.plan(), sub.startDate(), expiry, graceEnd, status);
    }

    public String resolvePromoCode(String subscriptionId) {
        return repository.findById(subscriptionId)
                .flatMap(sub -> Optional.ofNullable(sub.promoCode()))
                .map(String::toUpperCase)
                .orElseGet(() -> "NO_PROMO_APPLIED");
    }

    public void printTimeZoneAudit(String subscriptionId) {
        Subscription sub = repository.findById(subscriptionId)
                .orElseThrow(() -> new SubscriptionNotFoundException("Missing ID: " + subscriptionId));

        ZonedDateTime activatedIst = sub.activatedAtIst();
        ZonedDateTime activatedUtc = activatedIst.withZoneSameInstant(UTC);

        // Exact end-of-day cutoff in IST converted to UTC
        ZonedDateTime expiryCutoffIst = ZonedDateTime.of(
                LocalDateTime.of(sub.expiryDate(), LocalTime.of(23, 59, 59)), IST);
        ZonedDateTime expiryCutoffUtc = expiryCutoffIst.withZoneSameInstant(UTC);

        Duration timeUntilCutoff = Duration.between(ZonedDateTime.now(IST), expiryCutoffIst);

        System.out.println("Activated (IST)     : " + activatedIst.format(DISPLAY_FMT));
        System.out.println("Activated (UTC)     : " + activatedUtc.format(DISPLAY_FMT));
        System.out.println("Expiry Cutoff (IST) : " + expiryCutoffIst.format(DISPLAY_FMT));
        System.out.println("Expiry Cutoff (UTC) : " + expiryCutoffUtc.format(DISPLAY_FMT));
        System.out.println("Exact Time Left     : " + timeUntilCutoff.toDays() + " days, "
                + timeUntilCutoff.toHoursPart() + " hours, " + timeUntilCutoff.toMinutesPart() + " mins");
    }
}