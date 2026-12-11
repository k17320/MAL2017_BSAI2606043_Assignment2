package com.example.sharedoffice.api;

import android.net.Uri;

/** API server address and the endpoint paths */
public final class ApiConstants {
    public static final String BASE_URL = "http://10.240.72.28/comp2000/coursework/";
    public static final int TIMEOUT_MS = 8000;

    private ApiConstants() {}

    public static String createStudent(String studentId) { return BASE_URL + "create_student/" + enc(studentId); }
    public static String createUser(String studentId) { return BASE_URL + "create_user/" + enc(studentId); }
    public static String readAllUsers(String studentId) { return BASE_URL + "read_all_users/" + enc(studentId); }
    public static String readUser(String studentId, String userId) {
        return BASE_URL + "read_user/" + enc(studentId) + "/" + enc(userId);
    }
    public static String updateUser(String studentId, String userId) {
        return BASE_URL + "update_user/" + enc(studentId) + "/" + enc(userId);
    }
    public static String deleteUser(String studentId, String userId) {
        return BASE_URL + "delete_user/" + enc(studentId) + "/" + enc(userId);
    }

    /** Path values are encoded so fix the shape of the URL. */
    private static String enc(String value) { return Uri.encode(value); }
}
