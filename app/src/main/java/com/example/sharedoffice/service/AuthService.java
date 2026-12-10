package com.example.sharedoffice.service;

import android.util.Patterns;

import com.example.sharedoffice.model.Result;
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.model.User;
import com.example.sharedoffice.repository.UserRepository;

import java.util.Locale;

public class AuthService {
    private final UserRepository users;

    public AuthService(UserRepository users) { this.users = users; }

    /** The role button the person pressed must match the account's real role. */
    public Result<User> login(String email, String password, Role requestedRole) {
        String e = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (e.isEmpty() || password == null || password.isEmpty()) {
            return Result.fail("Enter your email and password.");
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
            return Result.fail("Enter a valid email address.");
        }
        User u = users.authenticate(e, password);
        if (u == null) return Result.fail("Email or password is incorrect.");
        if (u.role != requestedRole) {
            String actual = u.role.name().toLowerCase(Locale.ROOT);
            return Result.fail("This is a " + actual + " account. Use the \"Log in (" + actual + ")\" button.");
        }
        return Result.ok(u, "Welcome, " + u.name);
    }

    /**
     * Self-registration. New accounts are ALWAYS employees: a manager account can never be
     * created from the app, so nobody can give themselves manager rights.
     */
    public Result<User> register(String name, String email, String password, String confirm) {
        String n = name == null ? "" : name.trim();
        String e = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (n.length() < 2 || n.length() > 50) return Result.fail("Enter your name (2 to 50 characters).");
        if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) return Result.fail("Enter a valid email address.");
        if (password == null || password.length() < 8
                || !password.matches(".*[A-Za-z].*") || !password.matches(".*[0-9].*")) {
            return Result.fail("Password must be at least 8 characters with a letter and a number.");
        }
        if (!password.equals(confirm)) return Result.fail("The two passwords do not match.");

        long id = users.create(n, e, password, Role.EMPLOYEE);
        if (id < 0) return Result.fail("An account with this email already exists.");
        return Result.ok(new User(id, n, e, Role.EMPLOYEE), "Account created.");
    }
}
