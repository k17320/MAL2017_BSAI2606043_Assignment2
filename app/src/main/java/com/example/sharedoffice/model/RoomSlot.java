package com.example.sharedoffice.model;

/** A room for one time slot. booking == null means the room is vacant. */
public class RoomSlot {
    public final Room room;
    public final Booking booking;

    public RoomSlot(Room room, Booking booking) {
        this.room = room;
        this.booking = booking;
    }
}
