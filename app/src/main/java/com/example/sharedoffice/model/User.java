package com.example.sharedoffice.model;

/** Never holds a password or hash. */
public class User {
    public final long id;
    public final String name;
    public final String email;
    public final Role role;

    public User(long id, String name, String email, Role role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }
}
