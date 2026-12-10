package com.example.sharedoffice.util;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Runs all database work on ONE background thread and posts the result to the UI thread.
 * A single thread also means "check for overlap, then insert" can never interleave,
 * so two requests cannot double-book a room.
 */
public final class AppExecutors {
    private static final ExecutorService DISK = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public interface Work<T> { T run() throws Exception; }
    public interface Done<T> { void accept(T result); }

    private AppExecutors() {}

    /** If the work throws, Done receives null (callers show a generic error). */
    public static <T> void async(Work<T> work, Done<T> done) {
        DISK.execute(() -> {
            T result = null;
            try {
                result = work.run();
            } catch (Exception e) {
                Log.e("AppExecutors", "Background task failed", e);
            }
            final T out = result;
            MAIN.post(() -> done.accept(out));
        });
    }
}
