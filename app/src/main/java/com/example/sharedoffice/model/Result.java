package com.example.sharedoffice.model;

/** Simple success/failure wrapper returned by the service layer. */
public class Result<T> {
    public final boolean ok;
    public final T data;
    public final String message;

    private Result(boolean ok, T data, String message) {
        this.ok = ok;
        this.data = data;
        this.message = message;
    }

    public static <T> Result<T> ok(T data, String message) { return new Result<>(true, data, message); }
    public static <T> Result<T> fail(String message) { return new Result<>(false, null, message); }
}
