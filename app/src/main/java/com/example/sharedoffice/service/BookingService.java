package com.example.sharedoffice.service;

import com.example.sharedoffice.model.Booking;
import com.example.sharedoffice.model.BookingOutcome;
import com.example.sharedoffice.model.BookingStatus;
import com.example.sharedoffice.model.Result;
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.model.Room;
import com.example.sharedoffice.model.RoomSlot;
import com.example.sharedoffice.model.User;
import com.example.sharedoffice.repository.BookingRepository;
import com.example.sharedoffice.repository.RoomRepository;
import com.example.sharedoffice.repository.UserRepository;
import com.example.sharedoffice.util.DateTimeUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * All booking rules live here (validation, overlap prevention, approvals, cancellations).
 * It depends on repository interfaces only, so the UI never touches SQL and the rules
 * can be unit-tested with fake repositories. Methods must be called from the worker thread.
 */
public class BookingService {
    private static final long MAX_DURATION = 8 * DateTimeUtil.HOUR;

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final UserRepository users;

    public BookingService(BookingRepository bookings, RoomRepository rooms, UserRepository users) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.users = users;
    }

    // ------------------------------------------------------------ rooms

    /**
     * Manager: every room, with the booking if it is taken.
     * Employee: only vacant rooms (booked rooms and who booked them are never returned).
     */
    public List<RoomSlot> getRoomSlots(Role role, long start, long end) {
        Map<Long, Booking> busy = new HashMap<>();
        for (Booking b : bookings.getApprovedOverlapping(start, end)) {
            if (!busy.containsKey(b.roomId)) busy.put(b.roomId, b);
        }
        List<RoomSlot> result = new ArrayList<>();
        for (Room r : rooms.getAll()) {
            Booking b = busy.get(r.id);
            if (b != null && role != Role.MANAGER) continue;
            result.add(new RoomSlot(r, b));
        }
        return result;
    }

    public List<Room> getAllRooms() { return rooms.getAll(); }

    public List<User> getEmployees(User actor) {
        requireManager(actor);
        return users.getEmployees();
    }

    // ------------------------------------------------------------ create

    /**
     * Employee: always books for themselves and the booking starts as PENDING.
     * Manager: can book for anyone and the booking is APPROVED straight away.
     */
    public BookingOutcome requestBooking(User actor, long forUserId, long roomId, long start, long end) {
        long now = System.currentTimeMillis();
        if (end <= start) return BookingOutcome.invalid("End time must be after the start time.");
        if (end - start > MAX_DURATION) return BookingOutcome.invalid("A booking can be up to 8 hours.");
        if (start < now - 60_000) return BookingOutcome.invalid("Choose a start time in the future.");

        Room room = rooms.getById(roomId);
        if (room == null) return BookingOutcome.invalid("That room no longer exists.");

        long targetId;
        String status;
        if (actor.role == Role.MANAGER) {
            targetId = forUserId > 0 ? forUserId : actor.id;
            if (targetId != actor.id && users.getById(targetId) == null) {
                return BookingOutcome.invalid("That person no longer exists.");
            }
            status = BookingStatus.APPROVED;
        } else {
            targetId = actor.id;
            status = BookingStatus.PENDING;
        }

        Booking clash = bookings.findOverlap(roomId, start, end, 0);
        if (clash != null) return conflict(room, clash, start, end);

        long id = bookings.insert(targetId, roomId, start, end, status, actor.id);
        return BookingOutcome.created(bookings.getById(id));
    }

    private BookingOutcome conflict(Room room, Booking clash, long start, long end) {
        long duration = end - start;

        // Next free start in the same room, right after the booking(s) in the way.
        long s = clash.endMillis;
        for (int i = 0; i < 10; i++) {
            Booking next = bookings.findOverlap(room.id, s, s + duration, 0);
            if (next == null) break;
            s = next.endMillis;
        }

        // Another room that is free for the original time.
        String otherRoom = null;
        for (RoomSlot slot : getRoomSlots(Role.EMPLOYEE, start, end)) {
            if (slot.room.id != room.id) { otherRoom = slot.room.name; break; }
        }

        String title = "Room already booked " + DateTimeUtil.timeRange(clash.startMillis, clash.endMillis);
        String hint = "Try " + DateTimeUtil.time(s) + (otherRoom != null ? " or " + otherRoom : "");
        return BookingOutcome.conflict(title, hint, s, s + duration);
    }

    // ------------------------------------------------------------ my bookings / cancel

    public List<Booking> getMyBookings(User actor) { return bookings.getByUser(actor.id); }

    /** Employees must ask the manager to cancel an APPROVED booking; everything else cancels at once. */
    public static boolean needsApproval(Role role, Booking b) {
        return role == Role.EMPLOYEE && BookingStatus.APPROVED.equals(b.status);
    }

    public static boolean canCancel(Booking b, long now) {
        if (b.cancellationId != 0) return false;
        if (BookingStatus.PENDING.equals(b.status)) return true;
        return BookingStatus.APPROVED.equals(b.status) && b.endMillis > now;
    }

    public Result<String> cancelBooking(User actor, long bookingId) {
        Booking b = bookings.getById(bookingId);
        if (b == null) return Result.fail("Booking not found.");
        if (b.userId != actor.id) return Result.fail("You can only cancel your own bookings.");
        if (!canCancel(b, System.currentTimeMillis())) return Result.fail("This booking can't be cancelled.");

        if (needsApproval(actor.role, b)) {
            bookings.insertCancellationRequest(b.id);
            return Result.ok("REQUESTED", "Cancellation request sent to your manager.");
        }
        bookings.updateStatus(b.id, BookingStatus.CANCELLED);
        return Result.ok("CANCELLED", "Booking cancelled.");
    }

    // ------------------------------------------------------------ manager: requests

    public List<Booking> getPendingBookings(User actor) {
        requireManager(actor);
        return bookings.getByStatus(BookingStatus.PENDING);
    }

    public List<Booking> getPendingCancellations(User actor) {
        requireManager(actor);
        return bookings.getPendingCancellations();
    }

    public Result<Booking> approveBooking(User actor, long bookingId) {
        requireManager(actor);
        Booking b = bookings.getById(bookingId);
        if (b == null || !BookingStatus.PENDING.equals(b.status)) {
            return Result.fail("This request has already been handled.");
        }
        if (b.endMillis <= System.currentTimeMillis()) {
            return Result.fail("This request is for a time that has passed. Reject it instead.");
        }
        // Re-check at approval time: another booking may have been approved for this slot meanwhile.
        Booking clash = bookings.findOverlap(b.roomId, b.startMillis, b.endMillis, b.id);
        if (clash != null) {
            return Result.fail(b.roomName + " is already booked "
                    + DateTimeUtil.timeRange(clash.startMillis, clash.endMillis)
                    + ". Reject this request or ask for another time.");
        }
        bookings.updateStatus(b.id, BookingStatus.APPROVED);
        return Result.ok(b, "Booking approved.");
    }

    public Result<Booking> rejectBooking(User actor, long bookingId) {
        requireManager(actor);
        Booking b = bookings.getById(bookingId);
        if (b == null || !BookingStatus.PENDING.equals(b.status)) {
            return Result.fail("This request has already been handled.");
        }
        bookings.updateStatus(b.id, BookingStatus.REJECTED);
        return Result.ok(b, "Booking rejected.");
    }

    public Result<Booking> resolveCancellation(User actor, Booking b, boolean approve) {
        requireManager(actor);
        if (b.cancellationId == 0) return Result.fail("This request has already been handled.");
        bookings.resolveCancellation(b.cancellationId, b.id, approve);
        return Result.ok(b, approve ? "Cancellation approved." : "Cancellation rejected.");
    }

    private void requireManager(User actor) {
        if (actor == null || actor.role != Role.MANAGER) {
            throw new SecurityException("Manager access required");
        }
    }
}
