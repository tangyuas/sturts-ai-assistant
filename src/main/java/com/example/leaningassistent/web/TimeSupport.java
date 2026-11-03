package com.example.leaningassistent.web;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import com.example.leaningassistent.config.AppProperties;

@Component
public class TimeSupport {

    private final ZoneId zone;

    public TimeSupport(AppProperties properties) {
        this.zone = ZoneId.of(properties.timeZone());
    }

    public ZoneId zone() {
        return zone;
    }

    public long now() {
        return System.currentTimeMillis();
    }

    public LocalDate today() {
        return Instant.ofEpochMilli(now()).atZone(zone).toLocalDate();
    }

    public String iso(long epochMillis) {
        return Instant.ofEpochMilli(epochMillis)
                .atZone(zone)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    public int minutesSince(long fromMillis) {
        return (int) Math.max(0, (now() - fromMillis) / 60_000);
    }
}
