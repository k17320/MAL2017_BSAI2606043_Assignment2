package com.example.sharedoffice.crud;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * A SECOND SQLite database file (crud_sandbox.db), completely separate from
 * shared_office.db. Testing CRUD here will never change rooms, bookings or accounts.
 */
public class CrudDatabaseHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "crud_sandbox.db";
    private static final int DB_VERSION = 1;
    private static CrudDatabaseHelper instance;

    public static synchronized CrudDatabaseHelper getInstance(Context context) {
        if (instance == null) instance = new CrudDatabaseHelper(context.getApplicationContext());
        return instance;
    }

    private CrudDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE crud_users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT NOT NULL UNIQUE, " +
                "password_hash TEXT NOT NULL, " +
                "salt TEXT NOT NULL, " +
                "firstname TEXT NOT NULL, " +
                "lastname TEXT NOT NULL, " +
                "email TEXT NOT NULL, " +
                "contact TEXT NOT NULL, " +
                "usertype TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS crud_users");
        onCreate(db);
    }
}
