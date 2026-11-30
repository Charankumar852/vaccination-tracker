package com.vaxtracker.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

/** "Today" in the configured business timezone (not the server's timezone, which is usually UTC). */
@Component
public class AppClock {
    private final ZoneId zone;

    public AppClock(@Value("${app.timezone}") String timezone) {
        this.zone = ZoneId.of(timezone);
    }

    public LocalDate today() { return LocalDate.now(zone); }
}
