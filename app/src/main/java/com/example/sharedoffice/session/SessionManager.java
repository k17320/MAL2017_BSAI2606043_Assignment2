package com.example.sharedoffice.session;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.model.User;

/** Keeps the logged-in user (id, name, email, role) in SharedPreferences. No password is stored. */
public class SessionManager {
    private static final String FILE = "session";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public void login(User u) {
        prefs.edit().putLong("id", u.id).putString("name", u.name)
                .putString("email", u.email).putString("role", u.role.name()).apply();
    }

    public boolean isLoggedIn() { return prefs.getLong("id", -1) != -1; }

    public User getUser() {
        if (!isLoggedIn()) return null;
        return new User(prefs.getLong("id", -1), prefs.getString("name", ""),
                prefs.getString("email", ""), Role.from(prefs.getString("role", "")));
    }

    public void clear() { prefs.edit().clear().apply(); }
}
