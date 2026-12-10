package com.example.sharedoffice.model;

/** A booking joined with the user name, room name and any pending cancellation request. */
public class Booking {
    public final long id;
    public final long userId;
    public final String userName;
    public final long roomId;
    public final String roomName;
    public final long startMillis;
    public final long endMillis;
    public final String status;
    /** Id of a PENDING cancellation request for this booking, or 0 if there is none. */
    public final long cancellationId;

    public Booking(long id, long userId, String userName, long roomId, String roomName,
                   long startMillis, long endMillis, String status, long cancellationId) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.roomId = roomId;
        this.roomName = roomName;
        this.startMillis = startMillis;
        this.endMillis = endMillis;
        this.status = status;
        this.cancellationId = cancellationId;
    }
}
