package com.example.sharedoffice.repository;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.sharedoffice.database.AppDatabaseHelper;
import com.example.sharedoffice.model.BookingSummary;
import com.example.sharedoffice.model.DashboardData;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** Read-only queries for the dashboard. Call from the background thread only. */
public class DashboardRepository {
    private final AppDatabaseHelper helper;

    public DashboardRepository(AppDatabaseHelper helper) { this.helper = helper; }

    /** Manager statistics are only queried when isManager is true. */
    public DashboardData load(long userId, boolean isManager) {
        SQLiteDatabase db = helper.getReadableDatabase();
        long now = System.currentTimeMillis();
        DashboardData d = new DashboardData();
        loadMyBookings(db, d, userId, now);
        if (isManager) loadManagerStats(db, d, now);
        return d;
    }

    private void loadMyBookings(SQLiteDatabase db, DashboardData d, long userId, long now) {
        String[] uid = {String.valueOf(userId)};

        List<BookingSummary> next = query(db,
                "SELECT b.id, r.name, b.start_time, b.end_time, b.status FROM bookings b " +
                "JOIN rooms r ON r.id = b.room_id " +
                "WHERE b.user_id = ? AND b.status = 'APPROVED' AND b.end_time > " + now +
                " ORDER BY b.start_time ASC LIMIT 1", uid);
        d.nextBooking = next.isEmpty() ? null : next.get(0);

        d.upcoming = query(db,
                "SELECT b.id, r.name, b.start_time, b.end_time, b.status FROM bookings b " +
                "JOIN rooms r ON r.id = b.room_id " +
                "WHERE b.user_id = ? AND b.status IN ('PENDING','APPROVED') AND b.end_time > " + now +
                " ORDER BY b.start_time ASC LIMIT 3", uid);

        try (Cursor c = db.rawQuery(
                "SELECT status, COUNT(*) FROM bookings WHERE user_id = ? GROUP BY status", uid)) {
            while (c.moveToNext()) {
                switch (c.getString(0)) {
                    case "PENDING":  d.pendingCount = c.getInt(1); break;
                    case "APPROVED": d.approvedCount = c.getInt(1); break;
                    case "REJECTED": d.rejectedCount = c.getInt(1); break;
                    default: break;
                }
            }
        }
    }

    private void loadManagerStats(SQLiteDatabase db, DashboardData d, long now) {
        d.totalRooms = scalar(db, "SELECT COUNT(*) FROM rooms");
        d.bookedNow = scalar(db, "SELECT COUNT(DISTINCT room_id) FROM bookings WHERE status = 'APPROVED' " +
                "AND start_time <= " + now + " AND end_time > " + now);
        d.pendingBookingRequests = scalar(db, "SELECT COUNT(*) FROM bookings WHERE status = 'PENDING'");
        d.pendingCancelRequests = scalar(db, "SELECT COUNT(*) FROM cancellations WHERE status = 'PENDING'");

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long dayStart = cal.getTimeInMillis();
        long dayEnd = dayStart + 24L * 60 * 60 * 1000;

        d.todaySchedule = query(db,
                "SELECT b.id, r.name, b.start_time, b.end_time, b.status FROM bookings b " +
                "JOIN rooms r ON r.id = b.room_id " +
                "WHERE b.status = 'APPROVED' AND b.start_time >= " + dayStart +
                " AND b.start_time < " + dayEnd + " ORDER BY b.start_time ASC", null);
    }

    private List<BookingSummary> query(SQLiteDatabase db, String sql, String[] args) {
        List<BookingSummary> list = new ArrayList<>();
        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                list.add(new BookingSummary(c.getLong(0), c.getString(1),
                        c.getLong(2), c.getLong(3), c.getString(4)));
            }
        }
        return list;
    }

    private int scalar(SQLiteDatabase db, String sql) {
        try (Cursor c = db.rawQuery(sql, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }
}
