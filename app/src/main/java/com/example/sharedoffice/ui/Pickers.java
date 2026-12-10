package com.example.sharedoffice.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;

import java.util.Calendar;

/** Small wrappers around the standard date and time dialogs. They return epoch millis. */
public final class Pickers {
    public interface Picked { void onPicked(long millis); }

    private Pickers() {}

    /** Picks a date; keeps the time of day from baseMillis. */
    public static void date(Context context, long baseMillis, Picked callback) {
        Calendar base = Calendar.getInstance();
        base.setTimeInMillis(baseMillis);
        DatePickerDialog dialog = new DatePickerDialog(context, (view, y, m, d) -> {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(baseMillis);
            c.set(y, m, d);
            callback.onPicked(c.getTimeInMillis());
        }, base.get(Calendar.YEAR), base.get(Calendar.MONTH), base.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    /** Picks a time of day; keeps the date from baseMillis. */
    public static void time(Context context, String title, long baseMillis, Picked callback) {
        Calendar base = Calendar.getInstance();
        base.setTimeInMillis(baseMillis);
        TimePickerDialog dialog = new TimePickerDialog(context, (view, hour, minute) -> {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(baseMillis);
            c.set(Calendar.HOUR_OF_DAY, hour);
            c.set(Calendar.MINUTE, minute);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            callback.onPicked(c.getTimeInMillis());
        }, base.get(Calendar.HOUR_OF_DAY), base.get(Calendar.MINUTE), false);
        dialog.setTitle(title);
        dialog.show();
    }
}
