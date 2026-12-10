package com.example.sharedoffice.util;

/** Turns a booking time into the reminder text shown on the dashboard. */
public final class ReminderFormatter {
    private ReminderFormatter() {}

    public static String countdown(long startMillis, long endMillis, long nowMillis) {
        if (nowMillis >= startMillis && nowMillis < endMillis) {
            return "In progress, ends in " + duration(endMillis - nowMillis);
        }
        long diff = startMillis - nowMillis;
        if (diff < 60_000) return "Starting now";
        return "Starts in " + duration(diff);
    }

    private static String duration(long millis) {
        long minutes = Math.max(1, millis / 60_000);
        long days = minutes / (24 * 60);
        long hours = (minutes % (24 * 60)) / 60;
        long mins = minutes % 60;
        if (days > 0) return days + (days == 1 ? " day" : " days");
        if (hours > 0) return hours + " h " + mins + " min";
        return mins + " min";
    }
}
