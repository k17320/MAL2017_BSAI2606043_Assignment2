package com.example.sharedoffice.api;

import com.android.volley.Response;
import com.android.volley.toolbox.StringRequest;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * StringRequest that send a JSON body (POST / PUT) and reply is kept as text
 */
public class JsonStringRequest extends StringRequest {
    private final byte[] body;

    /** jsonBody == null sends no body; "" sends an empty body (Content-Length: 0). */
    public JsonStringRequest(int method, String url, String jsonBody,
                             Response.Listener<String> onSuccess, Response.ErrorListener onError) {
        super(method, url, onSuccess, onError);
        this.body = jsonBody == null ? null : jsonBody.getBytes(StandardCharsets.UTF_8);
    }

    @Override public byte[] getBody() { return body; }

    @Override public String getBodyContentType() { return "application/json; charset=utf-8"; }

    @Override
    public Map<String, String> getHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Accept", "application/json");
        return headers;
    }
}
