package com.example.sharedoffice.repository;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.sharedoffice.database.AppDatabaseHelper;
import com.example.sharedoffice.model.Booking;
import com.example.sharedoffice.model.BookingStatus;

import java.util.ArrayList;
import java.util.List;

public class SqliteBookingRepository implements BookingRepository {
    /** Every booking query starts here: joins names and a pending cancellation (if any). */
    private static final String BASE =
            "SELECT b.id, b.user_id, u.name, b.room_id, r.name, b.start_time, b.end_time, b.status, c.id " +
            "FROM bookings b " +
            "JOIN users u ON u.id = b.user_id " +
            "JOIN rooms r ON r.id = b.room_id " +
            "LEFT JOIN cancellations c ON c.booking_id = b.id AND c.status = 'PENDING' ";

    private final AppDatabaseHelper helper;

    public SqliteBookingRepository(AppDatabaseHelper helper) { this.helper = helper; }

    @Override
    public long insert(long userId, long roomId, long start, long end, String status, long createdBy) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("room_id", roomId);
        v.put("start_time", start);
        v.put("end_time", end);
        v.put("status", status);
        v.put("created_by", createdBy);
        v.put("created_at", System.currentTimeMillis());
        return helper.getWritableDatabase().insertOrThrow("bookings", null, v);
    }

    @Override
    public Booking getById(long id) {
        List<Booking> list = query(BASE + "WHERE b.id = ?", String.valueOf(id));
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public Booking findOverlap(long roomId, long start, long end, long excludeBookingId) {
        // Two ranges overlap when each one starts before the other ends.
        String sql = BASE + "WHERE b.room_id = ? AND b.status = 'APPROVED' " +
                "AND b.start_time < " + end + " AND b.end_time > " + start +
                (excludeBookingId > 0 ? " AND b.id <> " + excludeBookingId : "") +
                " ORDER BY b.start_time LIMIT 1";
        List<Booking> list = query(sql, String.valueOf(roomId));
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Booking> getApprovedOverlapping(long start, long end) {
        return query(BASE + "WHERE b.status = 'APPROVED' AND b.start_time < " + end +
                " AND b.end_time > " + start + " ORDER BY b.start_time");
    }

    @Override
    public List<Booking> getByUser(long userId) {
        return query(BASE + "WHERE b.user_id = ? ORDER BY b.start_time DESC", String.valueOf(userId));
    }

    @Override
    public List<Booking> getByStatus(String status) {
        return query(BASE + "WHERE b.status = ? ORDER BY b.start_time ASC", status);
    }

    @Override
    public List<Booking> getPendingCancellations() {
        return query(BASE + "WHERE c.id IS NOT NULL AND b.status = 'APPROVED' ORDER BY b.start_time ASC");
    }

    @Override
    public void updateStatus(long bookingId, String status) {
        ContentValues v = new ContentValues();
        v.put("status", status);
        helper.getWritableDatabase().update("bookings", v, "id = ?", new String[]{String.valueOf(bookingId)});
    }

    @Override
    public void insertCancellationRequest(long bookingId) {
        ContentValues v = new ContentValues();
        v.put("booking_id", bookingId);
        v.put("status", "PENDING");
        v.put("requested_at", System.currentTimeMillis());
        helper.getWritableDatabase().insertOrThrow("cancellations", null, v);
    }

    @Override
    public void resolveCancellation(long cancellationId, long bookingId, boolean approve) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues c = new ContentValues();
            c.put("status", approve ? "APPROVED" : "REJECTED");
            db.update("cancellations", c, "id = ?", new String[]{String.valueOf(cancellationId)});
            if (approve) {
                ContentValues b = new ContentValues();
                b.put("status", BookingStatus.CANCELLED);
                db.update("bookings", b, "id = ?", new String[]{String.valueOf(bookingId)});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private List<Booking> query(String sql, String... args) {
        List<Booking> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(sql, args.length == 0 ? null : args)) {
            while (c.moveToNext()) {
                list.add(new Booking(c.getLong(0), c.getLong(1), c.getString(2), c.getLong(3),
                        c.getString(4), c.getLong(5), c.getLong(6), c.getString(7),
                        c.isNull(8) ? 0 : c.getLong(8)));
            }
        }
        return list;
    }
}
