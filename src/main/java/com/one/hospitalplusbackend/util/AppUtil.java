package com.one.hospitalplusbackend.util;

import java.time.Duration;
import java.time.LocalDateTime;

public class AppUtil {

    private AppUtil() {
    }

    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    public static String slug(String value) {
        if (value == null || value.isBlank()) {
            return "unknown";
        }

        return value.toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }

    public static String timeAgo(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }

        Duration duration = Duration.between(dateTime, LocalDateTime.now());

        long seconds = duration.getSeconds();
        long minutes = duration.toMinutes();
        long hours = duration.toHours();
        long days = duration.toDays();

        if (seconds < 60) {
            return seconds + " seconds ago";
        }

        if (minutes < 60) {
            return minutes + " minutes ago";
        }

        if (hours < 24) {
            return hours + " hours ago";
        }

        return days + " days ago";
    }
}