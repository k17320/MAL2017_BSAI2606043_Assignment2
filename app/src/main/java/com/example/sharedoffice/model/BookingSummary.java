package com.example.sharedoffice.model;

/** Lightweight row used only by the dashboard. */
public class BookingSummary {
    public final long bookingId;
    public final String roomName;
    public final long startMillis;
    public final long endMillis;
    public final String status;

    public BookingSummary(long bookingId, String roomName, long startMillis, long endMillis, String status) {
        this.bookingId = bookingId;
        this.roomName = roomName;
        this.startMillis = startMillis;
        this.endMillis = endMillis;
        this.status = status;
    }
}
