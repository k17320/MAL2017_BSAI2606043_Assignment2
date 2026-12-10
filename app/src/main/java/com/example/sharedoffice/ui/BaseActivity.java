package com.example.sharedoffice.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sharedoffice.AppContainer;
import com.example.sharedoffice.R;
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.model.User;
import com.example.sharedoffice.policy.RolePolicies;
import com.example.sharedoffice.policy.RolePolicy;
import com.example.sharedoffice.util.AppExecutors;
import com.example.sharedoffice.util.ThemeManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Every screen after login extends this. It enforces role-based access in code (not just by
 * hiding buttons): no session -> back to login; wrong role -> back to the dashboard.
 * Subclasses must do "if (!authorized) return;" right after super.onCreate().
 */
public abstract class BaseActivity extends AppCompatActivity {
    protected AppContainer app;
    protected User user;
    protected Role role;
    protected RolePolicy policy;
    protected boolean authorized = false;

    /** Override to restrict a screen to one role. null = any logged-in user. */
    protected Role requiredRole() { return null; }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        app = AppContainer.get(this);
        user = app.session.getUser();
        if (user == null) {
            goToLogin();
            return;
        }
        role = user.role;
        policy = RolePolicies.of(role);

        if (requiredRole() != null && requiredRole() != role) {
            Toast.makeText(this, "You don't have access to that screen.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
            return;
        }
        authorized = true;
    }

    // ---------------------------------------------------------------- shared UI helpers

    /** Fills the grey header (view_header.xml) and wires the Log Out button. */
    protected void setupHeader(String title) {
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(title);
        ThemeManager.bindToggle(this, findViewById(R.id.btnTheme));   // sun / moon button
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            app.session.clear();
            goToLogin();
        });
    }

    protected void tintPrimary(Button... buttons) {
        ColorStateList accent = ColorStateList.valueOf(getColor(policy.accentColorRes()));
        for (Button b : buttons) b.setBackgroundTintList(accent);
    }

    /** Inflates the role's tab menu and moves between tabs. Back stack stays Dashboard -> one tab. */
    protected void setupBottomNav(int selectedId) {
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.getMenu().clear();
        nav.inflateMenu(policy.navMenuRes());
        nav.setSelectedItemId(selectedId);

        ColorStateList colors = new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{getColor(policy.accentColorRes()), getColor(R.color.office_text_secondary)});
        nav.setItemIconTintList(colors);
        nav.setItemTextColor(colors);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedId) return true;
            Class<?> target = targetFor(id);
            if (target == null) return false;
            Intent i = new Intent(this, target);
            if (id == R.id.nav_home) i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
            if (!(this instanceof DashboardActivity)) finish();
            return false; // keep the current tab highlighted until the new screen opens
        });
    }

    private Class<?> targetFor(int id) {
        if (id == R.id.nav_home) return DashboardActivity.class;
        if (id == R.id.nav_rooms) return RoomListActivity.class;
        if (id == R.id.nav_my_bookings) return MyBookingsActivity.class;
        if (id == R.id.nav_book) return RequestBookingActivity.class;
        if (id == R.id.nav_requests) return RequestsActivity.class;
        return null;
    }

    /** Runs work on the worker thread; the callback is skipped if this screen is already gone. */
    protected <T> void async(AppExecutors.Work<T> work, AppExecutors.Done<T> done) {
        AppExecutors.async(work, result -> {
            if (!isFinishing() && !isDestroyed()) done.accept(result);
        });
    }

    protected void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    protected void toastError() {
        toast("Something went wrong. Please try again.");
    }

    protected void goToLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    protected void setVisible(View v, boolean visible) {
        v.setVisibility(visible ? View.VISIBLE : View.GONE);
    }
}
