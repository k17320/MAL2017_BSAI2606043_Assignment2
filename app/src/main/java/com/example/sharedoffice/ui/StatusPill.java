package com.example.sharedoffice.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

import com.example.sharedoffice.R;
import com.example.sharedoffice.model.Booking;
import com.example.sharedoffice.model.BookingStatus;

/** Rounded status label (Pending / Approved / Booked ...), same colours as the Figma pills. */
public final class StatusPill {
    public enum Tone { GREEN, AMBER, RED, GREY }

    private StatusPill() {}

    public static void set(TextView tv, String text, Tone tone) {
        Context c = tv.getContext();
        int bg;
        int fg;
        switch (tone) {
            case GREEN: bg = c.getColor(R.color.pill_green_bg); fg = c.getColor(R.color.pill_green_fg); break;
            case AMBER: bg = c.getColor(R.color.pill_amber_bg); fg = c.getColor(R.color.pill_amber_fg); break;
            case RED:   bg = c.getColor(R.color.pill_red_bg);   fg = c.getColor(R.color.pill_red_fg);   break;
            default:    bg = c.getColor(R.color.pill_grey_bg);  fg = c.getColor(R.color.pill_grey_fg);  break;
        }
        float density = tv.getResources().getDisplayMetrics().density;
        GradientDrawable d = new GradientDrawable();
        d.setColor(bg);
        d.setCornerRadius(12 * density);
        tv.setBackground(d);
        tv.setTextColor(fg);
        tv.setText(text);
        int h = (int) (10 * density);
        int v = (int) (2 * density);
        tv.setPadding(h, v, h, v);
    }

    public static void forStatus(TextView tv, String status) {
        switch (status) {
            case BookingStatus.APPROVED:  set(tv, "Approved", Tone.GREEN); break;
            case BookingStatus.PENDING:   set(tv, "Pending", Tone.AMBER); break;
            case BookingStatus.REJECTED:  set(tv, "Rejected", Tone.RED); break;
            case BookingStatus.CANCELLED: set(tv, "Cancelled", Tone.GREY); break;
            default:                      set(tv, status, Tone.GREY); break;
        }
    }

    public static void forBooking(TextView tv, Booking b) {
        if (b.cancellationId != 0) set(tv, "Cancel requested", Tone.AMBER);
        else forStatus(tv, b.status);
    }
}
