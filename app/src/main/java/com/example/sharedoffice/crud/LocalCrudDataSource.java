package com.example.sharedoffice.crud;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import com.example.sharedoffice.model.Result;
import com.example.sharedoffice.util.AppExecutors;
import com.example.sharedoffice.util.PasswordHasher;
import com.example.sharedoffice.util.ResultCallback;

import java.util.ArrayList;
import java.util.List;

/** CRUD on the local sandbox database. All SQL runs on the worker thread. */
public class LocalCrudDataSource implements CrudDataSource {
    private static final String TABLE = "crud_users";
    private final CrudDatabaseHelper helper;

    public LocalCrudDataSource(Context context) {
        helper = CrudDatabaseHelper.getInstance(context);
    }

    @Override public String label() { return "local database"; }

    @Override
    public void readAll(ResultCallback<List<CrudUser>> callback) {
        AppExecutors.async(this::queryAll, list -> {
            if (list == null) callback.onError("Could not read the local database.");
            else callback.onSuccess(list);
        });
    }

    @Override
    public void create(CrudUser user, ResultCallback<String> callback) {
        AppExecutors.async(() -> insert(user), r -> deliver(r, callback));
    }

    @Override
    public void update(CrudUser user, ResultCallback<String> callback) {
        AppExecutors.async(() -> change(user), r -> deliver(r, callback));
    }

    @Override
    public void delete(CrudUser user, ResultCallback<String> callback) {
        AppExecutors.async(() -> remove(user), r -> deliver(r, callback));
    }

    // ------------------------------------------------------------ worker thread

    private List<CrudUser> queryAll() {
        List<CrudUser> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, username, firstname, lastname, email, contact, usertype " +
                "FROM " + TABLE + " ORDER BY id", null)) {
            while (c.moveToNext()) {
                // the password hash is never read back into the app
                list.add(new CrudUser(String.valueOf(c.getLong(0)), c.getString(1), "",
                        c.getString(2), c.getString(3), c.getString(4), c.getString(5), c.getString(6)));
            }
        }
        return list;
    }

    private Result<String> insert(CrudUser u) {
        ContentValues v = values(u);
        String salt = PasswordHasher.newSalt();
        v.put("salt", salt);
        v.put("password_hash", PasswordHasher.hash(u.password, salt));
        try {
            helper.getWritableDatabase().insertOrThrow(TABLE, null, v);
            return Result.ok("ok", "Created user \"" + u.username + "\" in the local database.");
        } catch (SQLiteConstraintException e) {
            return Result.fail("Username \"" + u.username + "\" already exists.");
        }
    }

    private Result<String> change(CrudUser u) {
        ContentValues v = values(u);
        if (!u.password.isEmpty()) {                       // blank password = keep the old one
            String salt = PasswordHasher.newSalt();
            v.put("salt", salt);
            v.put("password_hash", PasswordHasher.hash(u.password, salt));
        }
        try {
            int rows = helper.getWritableDatabase().update(TABLE, v, "id = ?", new String[]{u.id});
            return rows == 0 ? Result.<String>fail("User not found (it may have been deleted).")
                    : Result.ok("ok", "Updated user \"" + u.username + "\" in the local database.");
        } catch (SQLiteConstraintException e) {
            return Result.fail("Username \"" + u.username + "\" already exists.");
        }
    }

    private Result<String> remove(CrudUser u) {
        int rows = helper.getWritableDatabase().delete(TABLE, "id = ?", new String[]{u.id});
        return rows == 0 ? Result.<String>fail("User not found (it may have been deleted).")
                : Result.ok("ok", "Deleted user \"" + u.username + "\" from the local database.");
    }

    private ContentValues values(CrudUser u) {
        ContentValues v = new ContentValues();
        v.put("username", u.username);
        v.put("firstname", u.firstname);
        v.put("lastname", u.lastname);
        v.put("email", u.email);
        v.put("contact", u.contact);
        v.put("usertype", u.usertype);
        return v;
    }

    private void deliver(Result<String> r, ResultCallback<String> cb) {
        if (r == null) cb.onError("Something went wrong with the local database.");
        else if (r.ok) cb.onSuccess(r.message);
        else cb.onError(r.message);
    }
}
