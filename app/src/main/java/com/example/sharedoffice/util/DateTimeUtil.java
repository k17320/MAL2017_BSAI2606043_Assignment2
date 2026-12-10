package com.example.sharedoffice.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateTimeUtil {
    public static final long HOUR = 60L * 60 * 1000;
    private static final Locale L = Locale.ENGLISH; // same wording on every device ("Tue 18 Nov", "2:00 PM")

    private DateTimeUtil() {}

    /** The next full hour after "now" (the default search slot). */
    public static long nextHour(long now) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(now);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.HOUR_OF_DAY, 1);
        return c.getTimeInMillis();
    }

    public static String dateTime(long m) { return new SimpleDateFormat("EEE d MMM, h:mm a", L).format(new Date(m)); }
    public static String fullDate(long m) { return new SimpleDateFormat("EEE d MMM yyyy", L).format(new Date(m)); }
    public static String time(long m) { return new SimpleDateFormat("h:mm a", L).format(new Date(m)); }
    public static String timeRange(long s, long e) { return time(s) + " - " + time(e); }
    public static String dateTimeRange(long s, long e) { return dateTime(s) + " - " + time(e); }
}
