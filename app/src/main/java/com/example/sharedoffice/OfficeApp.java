package com.example.sharedoffice;

import android.app.Application;

import com.example.sharedoffice.session.SessionManager;
import com.example.sharedoffice.util.ThemeManager;

/** Runs before any screen opens each time the app process starts. */
public class OfficeApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.apply(this);
        // Every fresh start of the app begins at the login page: forget any earlier login.
        new SessionManager(this).clear();
    }
}