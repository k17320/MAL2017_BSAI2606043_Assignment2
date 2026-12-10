package com.example.sharedoffice.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.sharedoffice.util.DateTimeUtil;
import com.example.sharedoffice.util.PasswordHasher;

/**
 * Singleton SQLite helper. Creating the helper does not open the database; the first
 * getWritableDatabase() call does, so it is only ever called from the background thread.
 */
public class AppDatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "shared_office.db";
    private static final int DB_VERSION = 1;
    private static AppDatabaseHelper instance;

    public static synchronized AppDatabaseHelper getInstance(Context context) {
        if (instance == null) instance = new AppDatabaseHelper(context.getApplicationContext());
        return instance;
    }

    private AppDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, " +
                "password_hash TEXT NOT NULL, " +
                "salt TEXT NOT NULL, " +
                "role TEXT NOT NULL CHECK (role IN ('EMPLOYEE','MANAGER')))");

        db.execSQL("CREATE TABLE rooms (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL UNIQUE, " +
                "seats INTEGER NOT NULL, " +
                "type TEXT NOT NULL CHECK (type IN ('MEETING','SEMINAR')))");

        db.execSQL("CREATE TABLE bookings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL REFERENCES users(id), " +
                "room_id INTEGER NOT NULL REFERENCES rooms(id), " +
                "start_time INTEGER NOT NULL, " +
                "end_time INTEGER NOT NULL, " +
                "status TEXT NOT NULL CHECK (status IN ('PENDING','APPROVED','REJECTED','CANCELLED')), " +
                "created_by INTEGER NOT NULL REFERENCES users(id), " +
                "created_at INTEGER NOT NULL, " +
                "CHECK (end_time > start_time))");

        db.execSQL("CREATE TABLE cancellations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "booking_id INTEGER NOT NULL REFERENCES bookings(id) ON DELETE CASCADE, " +
                "status TEXT NOT NULL CHECK (status IN ('PENDING','APPROVED','REJECTED')), " +
                "requested_at INTEGER NOT NULL)");

        db.execSQL("CREATE INDEX idx_bookings_room_time ON bookings (room_id, start_time, end_time)");
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Development only: rebuild. A real app would migrate the data.
        db.execSQL("DROP TABLE IF EXISTS cancellations");
        db.execSQL("DROP TABLE IF EXISTS bookings");
        db.execSQL("DROP TABLE IF EXISTS rooms");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    // ------------------------------------------------------------------ seed data

    private void seed(SQLiteDatabase db) {
        long sarah = addUser(db, "Sarah", "manager@office.com", "manager123", "MANAGER");
        long ali = addUser(db, "Ali", "ali@office.com", "password123", "EMPLOYEE");
        long mei = addUser(db, "Mei", "mei@office.com", "password123", "EMPLOYEE");

        long mr1 = addRoom(db, "Meeting Room 1", 4, "MEETING");
        long mr2 = addRoom(db, "Meeting Room 2", 6, "MEETING");
        addRoom(db, "Meeting Room 3", 6, "MEETING");
        long mr4 = addRoom(db, "Meeting Room 4", 8, "MEETING");
        addRoom(db, "Meeting Room 5", 10, "MEETING");
        long sr1 = addRoom(db, "Seminar Room 1", 30, "SEMINAR");
        long sr2 = addRoom(db, "Seminar Room 2", 24, "SEMINAR");

        long base = DateTimeUtil.nextHour(System.currentTimeMillis());
        long h = DateTimeUtil.HOUR;

        addBooking(db, mei, mr1, base, base + h, "APPROVED");                   // room 1 busy at the default slot
        addBooking(db, sarah, sr1, base + h, base + 2 * h, "APPROVED");         // manager reminder
        addBooking(db, ali, mr2, base + 2 * h, base + 3 * h, "APPROVED");       // employee reminder
        addBooking(db, ali, mr4, base + 26 * h, base + 27 * h, "PENDING");      // waiting for the manager
        addBooking(db, mei, sr2, base + 28 * h, base + 29 * h, "PENDING");      // waiting for the manager
        long approvedForCancel = addBooking(db, ali, sr1, base + 48 * h, base + 49 * h, "APPROVED");

        ContentValues c = new ContentValues();
        c.put("booking_id", approvedForCancel);
        c.put("status", "PENDING");
        c.put("requested_at", System.currentTimeMillis());
        db.insert("cancellations", null, c);
    }

    private long addUser(SQLiteDatabase db, String name, String email, String password, String role) {
        String salt = PasswordHasher.newSalt();
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email);
        v.put("salt", salt);
        v.put("password_hash", PasswordHasher.hash(password, salt));
        v.put("role", role);
        return db.insert("users", null, v);
    }

    private long addRoom(SQLiteDatabase db, String name, int seats, String type) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("seats", seats);
        v.put("type", type);
        return db.insert("rooms", null, v);
    }

    private long addBooking(SQLiteDatabase db, long userId, long roomId, long start, long end, String status) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("room_id", roomId);
        v.put("start_time", start);
        v.put("end_time", end);
        v.put("status", status);
        v.put("created_by", userId);
        v.put("created_at", System.currentTimeMillis());
        return db.insert("bookings", null, v);
    }
}
