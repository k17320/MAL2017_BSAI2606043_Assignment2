package com.example.sharedoffice;

import android.app.Application;

import com.example.sharedoffice.util.ThemeManager;

/** Runs before any screen opens, so the saved light/dark choice is applied from the start. */
public class OfficeApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.apply(this);
    }
}
