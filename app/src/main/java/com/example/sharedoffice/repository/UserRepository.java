package com.example.sharedoffice.repository;

import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.model.User;

import java.util.List;

public interface UserRepository {
    /** Returns the user if the email and password match, otherwise null. */
    User authenticate(String email, String password);
    User getById(long id);
    List<User> getEmployees();
    /** Creates an account. Returns the new id, or -1 if the email is already registered. */
    long create(String name, String email, String password, Role role);
}
