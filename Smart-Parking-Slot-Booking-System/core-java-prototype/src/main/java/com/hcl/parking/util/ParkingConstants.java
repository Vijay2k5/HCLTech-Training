package com.hcl.parking.util;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

public final class ParkingConstants {
    private ParkingConstants() {
        // Prevent instantiation
    }

    // Indian vehicle plate format: e.g., TN01AB1234 or KA05M9999
    public static final String VEHICLE_PLATE_REGEX = "^[A-Z]{2}[0-9]{2}[A-Z]{1,2}[0-9]{4}$";
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static final BigDecimal OVERSTAY_MULTIPLIER = new BigDecimal("1.5");
    public static final BigDecimal EV_CHARGING_SURCHARGE_PER_HOUR = new BigDecimal("25.00");
    public static final int GRACE_PERIOD_MINUTES = 15;
}