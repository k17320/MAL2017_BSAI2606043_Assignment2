package com.example.sharedoffice.fakes;

import com.example.sharedoffice.model.Booking;
import com.example.sharedoffice.model.BookingStatus;
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.model.Room;
import com.example.sharedoffice.model.User;
import com.example.sharedoffice.repository.BookingRepository;
import com.example.sharedoffice.repository.RoomRepository;
import com.example.sharedoffice.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;

/** In-memory repositories so the booking rules can be tested without Android or SQLite. */
public final class FakeRepositories {
    private FakeRepositories() {}

    public static final User MANAGER = new User(1, "Sarah", "manager@office.com", Role.MANAGER);
    public static final User ALI = new User(2, "Ali", "ali@office.com", Role.EMPLOYEE);
    public static final User MEI = new User(3, "Mei", "mei@office.com", Role.EMPLOYEE);

    public static class Users implements UserRepository {
        private final List<User> all = new ArrayList<>(List.of(MANAGER, ALI, MEI));
        @Override public User authenticate(String email, String password) { return null; }
        @Override public User getById(long id) {
            for (User u : all) if (u.id == id) return u;
            return null;
        }
        @Override public List<User> getEmployees() {
            List<User> l = new ArrayList<>();
            for (User u : all) if (u.role == Role.EMPLOYEE) l.add(u);
            return l;
        }
        @Override public long create(String name, String email, String password, Role role) { return -1; }
    }

    public static class Rooms implements RoomRepository {
        private final List<Room> all = List.of(
                new Room(1, "Meeting Room 1", 4, "MEETING"),
                new Room(2, "Meeting Room 2", 6, "MEETING"),
                new Room(3, "Seminar Room 1", 30, "SEMINAR"));
        @Override public List<Room> getAll() { return all; }
        @Override public Room getById(long id) {
            for (Room r : all) if (r.id == id) return r;
            return null;
        }
    }

    public static class Bookings implements BookingRepository {
        private static class Row {
            long id, userId, roomId, start, end, cancellationId;
            String status, cancelStatus;
        }
        private final List<Row> rows = new ArrayList<>();
        private long nextId = 1, nextCancelId = 1;
        private final Users users;
        private final Rooms rooms;

        public Bookings(Users users, Rooms rooms) { this.users = users; this.rooms = rooms; }

        private Booking toBooking(Row r) {
            return new Booking(r.id, r.userId, users.getById(r.userId).name, r.roomId,
                    rooms.getById(r.roomId).name, r.start, r.end, r.status,
                    "PENDING".equals(r.cancelStatus) ? r.cancellationId : 0);
        }
        private Row find(long id) {
            for (Row r : rows) if (r.id == id) return r;
            return null;
        }

        @Override public long insert(long userId, long roomId, long start, long end, String status, long createdBy) {
            Row r = new Row();
            r.id = nextId++; r.userId = userId; r.roomId = roomId; r.start = start; r.end = end; r.status = status;
            rows.add(r);
            return r.id;
        }
        @Override public Booking getById(long id) { Row r = find(id); return r == null ? null : toBooking(r); }

        @Override public Booking findOverlap(long roomId, long start, long end, long excludeId) {
            Row best = null;
            for (Row r : rows) {
                if (r.roomId == roomId && BookingStatus.APPROVED.equals(r.status) && r.id != excludeId
                        && r.start < end && r.end > start && (best == null || r.start < best.start)) best = r;
            }
            return best == null ? null : toBooking(best);
        }
        @Override public List<Booking> getApprovedOverlapping(long start, long end) {
            List<Booking> l = new ArrayList<>();
            for (Row r : rows) if (BookingStatus.APPROVED.equals(r.status) && r.start < end && r.end > start) l.add(toBooking(r));
            return l;
        }
        @Override public List<Booking> getByUser(long userId) {
            List<Booking> l = new ArrayList<>();
            for (Row r : rows) if (r.userId == userId) l.add(toBooking(r));
            return l;
        }
        @Override public List<Booking> getByStatus(String status) {
            List<Booking> l = new ArrayList<>();
            for (Row r : rows) if (r.status.equals(status)) l.add(toBooking(r));
            return l;
        }
        @Override public List<Booking> getPendingCancellations() {
            List<Booking> l = new ArrayList<>();
            for (Row r : rows) if ("PENDING".equals(r.cancelStatus) && BookingStatus.APPROVED.equals(r.status)) l.add(toBooking(r));
            return l;
        }
        @Override public void updateStatus(long bookingId, String status) { find(bookingId).status = status; }
        @Override public void insertCancellationRequest(long bookingId) {
            Row r = find(bookingId); r.cancellationId = nextCancelId++; r.cancelStatus = "PENDING";
        }
        @Override public void resolveCancellation(long cancellationId, long bookingId, boolean approve) {
            Row r = find(bookingId);
            r.cancelStatus = approve ? "APPROVED" : "REJECTED";
            if (approve) r.status = BookingStatus.CANCELLED;
        }
    }
}
