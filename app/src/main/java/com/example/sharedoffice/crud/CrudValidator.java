package com.example.sharedoffice.crud;

import java.util.regex.Pattern;

/** set the input rules used for both data sources, so local and API use the same. */
public final class CrudValidator {
    public static final String[] USER_TYPES = {"student", "staff", "admin"};

    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.-]{3,30}$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern CONTACT = Pattern.compile("^\\+?[0-9]{6,15}$");
    private static final Pattern ID = Pattern.compile("^[A-Za-z0-9_-]{1,40}$");

    private CrudValidator() {}

    /** Returns an error message, or null when the user is valid. */
    public static String validate(CrudUser u, boolean passwordRequired) {
        if (!USERNAME.matcher(u.username).matches())
            return "Username: 3 to 30 letters, numbers, dot, dash or underscore.";
        if (passwordRequired && u.password.length() < 4)
            return "Password must be at least 4 characters.";
        if (u.firstname.isEmpty() || u.firstname.length() > 50) return "Enter a first name (up to 50 characters).";
        if (u.lastname.isEmpty() || u.lastname.length() > 50) return "Enter a last name (up to 50 characters).";
        if (!EMAIL.matcher(u.email).matches()) return "Enter a valid email address.";
        if (!CONTACT.matcher(u.contact).matches()) return "Contact: 6 to 15 digits (a leading + is allowed).";
        for (String t : USER_TYPES) if (t.equals(u.usertype)) return null;
        return "Choose a user type.";
    }

    /** Student ID go into the URL path, so only safe characters are allowed. */
    public static boolean isValidStudentId(String id) {
        return id != null && ID.matcher(id).matches();
    }
}
