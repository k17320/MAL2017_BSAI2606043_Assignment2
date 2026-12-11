package com.example.sharedoffice.crud;

/** for CRUD testing */
public class CrudUser {
    public final String id;        // "" until it exists (local row id, or the id the API uses)
    public final String username;
    public final String password;  // empty = "not provided / unchanged"
    public final String firstname;
    public final String lastname;
    public final String email;
    public final String contact;
    public final String usertype;

    public CrudUser(String id, String username, String password, String firstname,
                    String lastname, String email, String contact, String usertype) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.contact = contact;
        this.usertype = usertype;
    }

    public String fullName() { return (firstname + " " + lastname).trim(); }

    public CrudUser withPassword(String newPassword) {
        return new CrudUser(id, username, newPassword, firstname, lastname, email, contact, usertype);
    }
}
