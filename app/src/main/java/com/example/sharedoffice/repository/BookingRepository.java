package com.example.sharedoffice.repository;

import com.example.sharedoffice.model.Booking;

import java.util.List;

public interface BookingRepository {
    long insert(long userId, long roomId, long start, long end, String status, long createdBy);
    Booking getById(long id);

    /** First APPROVED booking in this room that overlaps [start, end), ignoring excludeBookingId. */
    Booking findOverlap(long roomId, long start, long end, long excludeBookingId);
    List<Booking> getApprovedOverlapping(long start, long end);

    List<Booking> getByUser(long userId);
    List<Booking> getByStatus(String status);
    List<Booking> getPendingCancellations();

    void updateStatus(long bookingId, String status);
    void insertCancellationRequest(long bookingId);
    /** Approve = booking becomes CANCELLED; reject = booking stays APPROVED. Done in one transaction. */
    void resolveCancellation(long cancellationId, long bookingId, boolean approve);
}
