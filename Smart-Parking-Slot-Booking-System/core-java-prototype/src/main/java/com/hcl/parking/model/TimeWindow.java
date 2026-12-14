package com.hcl.parking.model;

import java.time.Duration;
import java.time.LocalDateTime;

public record TimeWindow(LocalDateTime start, LocalDateTime end) {
    public TimeWindow {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end time must not be null.");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be strictly after start time.");
        }
    }

    public boolean overlapsWith(TimeWindow other) {
        return this.start.isBefore(other.end) && this.end.isAfter(other.start);
    }

    public long durationInMinutes() {
        return Duration.between(start, end).toMinutes();
    }
}