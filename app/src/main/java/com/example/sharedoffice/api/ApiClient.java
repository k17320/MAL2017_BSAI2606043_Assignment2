package com.example.sharedoffice.api;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

/**
 * Singleton Volley queue.
 * Volley sends every request on its own background network
 * and return the result on the main thread, so the UI not blocked.
 */
public final class ApiClient {
    private static ApiClient instance;
    private final RequestQueue queue;

    public static synchronized ApiClient getInstance(Context context) {
        if (instance == null) instance = new ApiClient(context.getApplicationContext());
        return instance;
    }

    private ApiClient(Context appContext) {
        queue = Volley.newRequestQueue(appContext);
    }

    public <T> void add(Request<T> request) { queue.add(request); }

    public void cancelAll(Object tag) { queue.cancelAll(tag); }
}
