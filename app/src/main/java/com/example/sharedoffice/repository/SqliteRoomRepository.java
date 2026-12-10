package com.example.sharedoffice.repository;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.sharedoffice.database.AppDatabaseHelper;
import com.example.sharedoffice.model.Room;

import java.util.ArrayList;
import java.util.List;

public class SqliteRoomRepository implements RoomRepository {
    private final AppDatabaseHelper helper;

    public SqliteRoomRepository(AppDatabaseHelper helper) { this.helper = helper; }

    @Override
    public List<Room> getAll() {
        List<Room> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, name, seats, type FROM rooms ORDER BY id", null)) {
            while (c.moveToNext()) {
                list.add(new Room(c.getLong(0), c.getString(1), c.getInt(2), c.getString(3)));
            }
        }
        return list;
    }

    @Override
    public Room getById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, name, seats, type FROM rooms WHERE id = ?",
                new String[]{String.valueOf(id)})) {
            return c.moveToFirst()
                    ? new Room(c.getLong(0), c.getString(1), c.getInt(2), c.getString(3))
                    : null;
        }
    }
}
