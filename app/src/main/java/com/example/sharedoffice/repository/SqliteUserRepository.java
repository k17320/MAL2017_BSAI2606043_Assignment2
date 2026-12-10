package com.example.sharedoffice.repository;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.sharedoffice.database.AppDatabaseHelper;
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.model.User;
import com.example.sharedoffice.util.PasswordHasher;

import java.util.ArrayList;
import java.util.List;

public class SqliteUserRepository implements UserRepository {
    private final AppDatabaseHelper helper;

    public SqliteUserRepository(AppDatabaseHelper helper) { this.helper = helper; }

    @Override
    public User authenticate(String email, String password) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT id, name, email, role, password_hash, salt FROM users WHERE email = ?",
                new String[]{email})) {
            if (!c.moveToFirst()) return null;
            if (!PasswordHasher.matches(password, c.getString(5), c.getString(4))) return null;
            return new User(c.getLong(0), c.getString(1), c.getString(2), Role.from(c.getString(3)));
        }
    }

    @Override
    public User getById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, name, email, role FROM users WHERE id = ?",
                new String[]{String.valueOf(id)})) {
            return c.moveToFirst()
                    ? new User(c.getLong(0), c.getString(1), c.getString(2), Role.from(c.getString(3)))
                    : null;
        }
    }

    @Override
    public List<User> getEmployees() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT id, name, email, role FROM users WHERE role = 'EMPLOYEE' ORDER BY name", null)) {
            while (c.moveToNext()) {
                list.add(new User(c.getLong(0), c.getString(1), c.getString(2), Role.from(c.getString(3))));
            }
        }
        return list;
    }

    @Override
    public long create(String name, String email, String password, Role role) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try (Cursor c = db.rawQuery("SELECT 1 FROM users WHERE email = ?", new String[]{email})) {
            if (c.moveToFirst()) return -1;                  // already registered
        }
        String salt = PasswordHasher.newSalt();
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email);
        v.put("salt", salt);
        v.put("password_hash", PasswordHasher.hash(password, salt));   // never store the plain password
        v.put("role", role.name());
        return db.insert("users", null, v);
    }
}
