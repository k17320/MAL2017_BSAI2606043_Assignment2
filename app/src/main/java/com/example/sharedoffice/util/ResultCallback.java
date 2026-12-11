package com.example.sharedoffice.util;

/**pop up message for the status */
public interface ResultCallback<T> {
    void onSuccess(T result);
    void onError(String message);
}
