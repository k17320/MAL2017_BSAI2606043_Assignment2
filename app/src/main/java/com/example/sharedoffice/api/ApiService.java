package com.example.sharedoffice.api;

import android.content.Context;
import android.os.SystemClock;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.example.sharedoffice.crud.CrudUser;
import com.example.sharedoffice.util.ResultCallback;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * a connection test. Results come back on the main UI
 * Passwords are only put in the request body: never logged and show
 */
public class ApiService {
    public static final String TAG = "crud_api";

    private final ApiClient client;

    public ApiService(Context context) {
        client = ApiClient.getInstance(context);
    }

    // ------------------------------------------------------------------ connection test

    /** Any HTTP reply (even 404) proves the server is reachable; only a network failure is an error. */
    public void testConnection(ResultCallback<String> cb) {
        final long start = SystemClock.elapsedRealtime();
        final int[] status = {0};
        StringRequest request = new StringRequest(Request.Method.GET, ApiConstants.BASE_URL,
                body -> cb.onSuccess("Connected: the server replied (HTTP " + status[0] + ") in "
                        + (SystemClock.elapsedRealtime() - start) + " ms."),
                error -> {
                    if (error.networkResponse != null) {
                        cb.onSuccess("Connected: the server replied (HTTP " + error.networkResponse.statusCode
                                + ") in " + (SystemClock.elapsedRealtime() - start) + " ms.");
                    } else {
                        cb.onError(describe(error));
                    }
                }) {
            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
                status[0] = response.statusCode;
                return super.parseNetworkResponse(response);
            }
        };
        send(request);
    }

    // ------------------------------------------------------------------ 1. create student database

    public void createStudent(String studentId, ResultCallback<String> cb) {
        send(new JsonStringRequest(Request.Method.POST, ApiConstants.createStudent(studentId), "",
                body -> cb.onSuccess(message(body, "Student database created.")),
                error -> cb.onError(describe(error))));
    }

    // ------------------------------------------------------------------ 2. create user

    public void createUser(String studentId, CrudUser user, ResultCallback<String> cb) {
        send(new JsonStringRequest(Request.Method.POST, ApiConstants.createUser(studentId), toJson(user),
                body -> cb.onSuccess(message(body, "User created.")),
                error -> cb.onError(describe(error))));
    }

    // ------------------------------------------------------------------ 3. read all users

    public void readAllUsers(String studentId, ResultCallback<List<CrudUser>> cb) {
        send(new JsonStringRequest(Request.Method.GET, ApiConstants.readAllUsers(studentId), null,
                body -> {
                    try {
                        cb.onSuccess(parseUsers(body));
                    } catch (JSONException e) {
                        cb.onError("The server replied in an unexpected format.");
                    }
                },
                error -> cb.onError(describe(error))));
    }

    // ------------------------------------------------------------------ 4. read one user

    public void readUser(String studentId, String userId, ResultCallback<CrudUser> cb) {
        send(new JsonStringRequest(Request.Method.GET, ApiConstants.readUser(studentId, userId), null,
                body -> {
                    try {
                        JSONObject root = new JSONObject(body);
                        JSONObject o = root.optJSONObject("user");
                        cb.onSuccess(fromJson(o != null ? o : root));
                    } catch (JSONException e) {
                        cb.onError("The server replied in an unexpected format.");
                    }
                },
                error -> cb.onError(describe(error))));
    }

    // ------------------------------------------------------------------ 5. update user

    public void updateUser(String studentId, String userId, CrudUser user, ResultCallback<String> cb) {
        send(new JsonStringRequest(Request.Method.PUT, ApiConstants.updateUser(studentId, userId), toJson(user),
                body -> cb.onSuccess(message(body, "User updated.")),
                error -> cb.onError(describe(error))));
    }

    // ------------------------------------------------------------------ 6. delete user

    public void deleteUser(String studentId, String userId, ResultCallback<String> cb) {
        send(new JsonStringRequest(Request.Method.DELETE, ApiConstants.deleteUser(studentId, userId), null,
                body -> cb.onSuccess(message(body, "User deleted.")),
                error -> cb.onError(describe(error))));
    }

    // ------------------------------------------------------------------ helpers

    private void send(Request<?> request) {
        // 0 retries: Volley would otherwise silently repeat a timed-out POST and could create a user twice.
        request.setRetryPolicy(new DefaultRetryPolicy(ApiConstants.TIMEOUT_MS, 0, 1f));
        request.setShouldCache(false);
        request.setTag(TAG);
        client.add(request);
    }

    private static String toJson(CrudUser u) {
        try {
            JSONObject o = new JSONObject();
            o.put("username", u.username);
            o.put("password", u.password);
            o.put("firstname", u.firstname);
            o.put("lastname", u.lastname);
            o.put("email", u.email);
            o.put("contact", u.contact);
            o.put("usertype", u.usertype);
            return o.toString();
        } catch (JSONException e) {
            throw new IllegalStateException("Could not build the request", e);
        }
    }

    private static List<CrudUser> parseUsers(String body) throws JSONException {
        List<CrudUser> list = new ArrayList<>();
        JSONArray array = new JSONObject(body).optJSONArray("users");
        if (array == null) return list;
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.optJSONObject(i);
            if (o != null) list.add(fromJson(o));
        }
        return list;
    }

    // server identifies a user by USERNAME in the URL (update_user/{student_id}/{username}).
    // The "_id" it also sends is an internal database id and is not accepted in the URL.
    private static CrudUser fromJson(JSONObject o) {
        String username = str(o, "username");
        return new CrudUser(username, username, str(o, "password"), str(o, "firstname"),
                str(o, "lastname"), str(o, "email"), str(o, "contact"), str(o, "usertype"));
    }

    private static String str(JSONObject o, String key) {
        return (o.has(key) && !o.isNull(key)) ? o.optString(key, "") : "";
    }

    private static String message(String body, String fallback) {
        try {
            String m = new JSONObject(body).optString("message", "");
            return m.isEmpty() ? fallback : m;
        } catch (JSONException e) {
            return fallback;
        }
    }

    /** Turns a Volley error into a sentence */
    static String describe(VolleyError error) {
        if (error instanceof TimeoutError) {
            return "The server did not answer in time. Check you are on the university network or VPN.";
        }
        NetworkResponse r = error.networkResponse;
        if (r != null) {
            String detail = detail(r.data);
            switch (r.statusCode) {
                case 400: return "The server rejected the data (400)" + suffix(detail);
                case 404: return "Not found (404)" + suffix(detail);
                case 401:
                case 403: return "Not allowed (" + r.statusCode + ")" + suffix(detail);
                default:  return "Server error (HTTP " + r.statusCode + ")" + suffix(detail);
            }
        }
        if (error instanceof NoConnectionError) {
            return "Cannot reach the server. Check Wi-Fi / VPN and the student ID.";
        }
        return "Network problem. Please try again.";
    }

    private static String detail(byte[] data) {
        if (data == null || data.length == 0) return "";
        try {
            Object d = new JSONObject(new String(data, StandardCharsets.UTF_8)).opt("detail");
            return d instanceof String ? (String) d : "";
        } catch (JSONException e) {
            return "";
        }
    }

    private static String suffix(String detail) {
        return detail.isEmpty() ? "." : ": " + detail + ".";
    }
}
