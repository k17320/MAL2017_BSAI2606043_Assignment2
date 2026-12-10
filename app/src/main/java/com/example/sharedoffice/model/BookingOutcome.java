package com.example.sharedoffice.model;

/** Result of trying to create a booking: created, invalid, or clashing with another booking. */
public class BookingOutcome {
    public enum Type { CREATED, CONFLICT, INVALID }

    public final Type type;
    public final String title;          // e.g. "Room already booked 2:00 PM - 3:00 PM"
    public final String hint;           // e.g. "Try 3:00 PM or Meeting Room 4"
    public final Booking booking;       // set when CREATED
    public final long suggestedStart;   // set when CONFLICT
    public final long suggestedEnd;

    private BookingOutcome(Type type, String title, String hint, Booking booking, long s, long e) {
        this.type = type;
        this.title = title;
        this.hint = hint;
        this.booking = booking;
        this.suggestedStart = s;
        this.suggestedEnd = e;
    }

    public static BookingOutcome created(Booking b) { return new BookingOutcome(Type.CREATED, null, null, b, 0, 0); }
    public static BookingOutcome invalid(String msg) { return new BookingOutcome(Type.INVALID, msg, null, null, 0, 0); }
    public static BookingOutcome conflict(String title, String hint, long s, long e) {
        return new BookingOutcome(Type.CONFLICT, title, hint, null, s, e);
    }
}
