package com.example.sharedoffice.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.util.Log;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.sharedoffice.R;

/**
 * Light / dark switch for the whole app. The choice is saved, so it is kept after the app
 * is closed. Changing it makes every open screen redraw in the new theme.
 */
public final class ThemeManager {
    private static final String FILE = "settings";
    private static final String KEY_MODE = "night_mode";

    private ThemeManager() {}

    /** Call once at app start (OfficeApp). First launch follows the phone's setting. */
    public static void apply(Context context) {
        AppCompatDelegate.setDefaultNightMode(prefs(context).getInt(KEY_MODE,
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
    }

    /** Is this screen showing in dark mode right now? */
    public static boolean isNight(Context context) {
        int mask = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
    }

    public static void toggle(Context context) {
        int mode = isNight(context) ? AppCompatDelegate.MODE_NIGHT_NO : AppCompatDelegate.MODE_NIGHT_YES;
        prefs(context).edit().putInt(KEY_MODE, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);   // recreates the open screens
    }

    /** Sun icon in light mode, moon icon in dark mode; tapping switches. */
    public static void bindToggle(Context context, ImageButton button) {
        if (button == null) {
            // Happens when view_header.xml / activity_login.xml are still the OLD versions.
            Log.w("ThemeManager", "btnTheme not found in this layout - replace view_header.xml and activity_login.xml");
            return;
        }
        boolean night = isNight(context);
        button.setImageResource(night ? R.drawable.ic_moon : R.drawable.ic_sun);
        button.setColorFilter(context.getColor(R.color.office_text_primary)); // always visible on the grey header
        button.setVisibility(android.view.View.VISIBLE);
        button.setContentDescription(night ? "Switch to light mode" : "Switch to dark mode");
        button.setOnClickListener(v -> toggle(context));
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}