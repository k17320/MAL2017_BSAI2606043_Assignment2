package com.example.sharedoffice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.sharedoffice.R;
import com.example.sharedoffice.model.BookingSummary;
import com.example.sharedoffice.model.DashboardData;
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.util.DateTimeUtil;
import com.example.sharedoffice.util.ReminderFormatter;
import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Locale;

/** One dashboard for both roles. Manager-only data is not even queried for employees. */
public class DashboardActivity extends BaseActivity {
    private static final long TICK_MS = 60_000;

    private boolean isManager;
    private DashboardData data;

    private TextView tvGreeting, tvDate, tvReminderLabel, tvReminderRoom, tvReminderTime, tvEmptyReminder;
    private TextView tvCountA, tvCountB, tvCountC, lblCountA, lblCountB, lblCountC;
    private TextView tvRequestsTitle, tvRequestsSub, lblUpcoming;
    private MaterialCardView cardReminder, cardRequests;
    private LinearLayout listUpcoming, listToday, managerSection;

    private final Handler ticker = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            renderReminder();
            ticker.postDelayed(this, TICK_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!authorized) return;
        isManager = role == Role.MANAGER;

        setContentView(R.layout.activity_dashboard);
        bindViews();
        applyRoleStyle();
        setupHeader("Dashboard");
        setupBottomNav(R.id.nav_home);

        findViewById(R.id.btnFindRoom).setOnClickListener(v ->
                startActivity(new Intent(this, RoomListActivity.class)));
        findViewById(R.id.btnReviewRequests).setOnClickListener(v ->
                startActivity(new Intent(this, RequestsActivity.class)));

        // CRUD testing tools: shown only when the role's policy allows it (manager)
        View crud = findViewById(R.id.btnCrudTools);
        setVisible(crud, policy.canUseCrudTools());
        crud.setOnClickListener(v -> startActivity(new Intent(this, CrudHubActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!authorized) return;
        loadData();                               // refresh after booking / approving elsewhere
        ticker.postDelayed(tick, TICK_MS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        ticker.removeCallbacks(tick);
    }

    private void loadData() {
        async(() -> app.dashboard.load(user.id, isManager), result -> {
            if (result == null) { toastError(); return; }
            data = result;
            render();
        });
    }

    private void render() {
        tvGreeting.setText("Hi, " + user.name);
        tvDate.setText(DateTimeUtil.fullDate(System.currentTimeMillis()));
        renderReminder();

        if (isManager) {
            int total = data.pendingBookingRequests + data.pendingCancelRequests;
            tvCountA.setText(String.valueOf(data.bookedNow));
            tvCountB.setText(String.valueOf(Math.max(0, data.totalRooms - data.bookedNow)));
            tvCountC.setText(String.valueOf(total));
            tvRequestsTitle.setText(total == 0 ? "No requests waiting" : total + " requests waiting");
            tvRequestsSub.setText(data.pendingBookingRequests + " booking, "
                    + data.pendingCancelRequests + " cancellation");
            fillList(listToday, data.todaySchedule, true);
        } else {
            tvCountA.setText(String.valueOf(data.pendingCount));
            tvCountB.setText(String.valueOf(data.approvedCount));
            tvCountC.setText(String.valueOf(data.rejectedCount));
        }
        fillList(listUpcoming, data.upcoming, false);
    }

    private void renderReminder() {
        if (data == null) return;
        BookingSummary b = data.nextBooking;
        if (b == null) {
            cardReminder.setVisibility(View.GONE);
            tvEmptyReminder.setVisibility(View.VISIBLE);
            return;
        }
        cardReminder.setVisibility(View.VISIBLE);
        tvEmptyReminder.setVisibility(View.GONE);
        tvReminderLabel.setText("Reminder: " + ReminderFormatter.countdown(
                b.startMillis, b.endMillis, System.currentTimeMillis()).toLowerCase(Locale.ENGLISH));
        tvReminderRoom.setText(b.roomName);
        tvReminderTime.setText(DateTimeUtil.dateTimeRange(b.startMillis, b.endMillis));
    }

    private void fillList(LinearLayout container, List<BookingSummary> items, boolean booked) {
        container.removeAllViews();
        for (BookingSummary b : items) {
            View row = LayoutInflater.from(this).inflate(R.layout.item_booking_summary, container, false);
            ((TextView) row.findViewById(R.id.tvRoom)).setText(b.roomName);
            ((TextView) row.findViewById(R.id.tvTime)).setText(
                    booked ? DateTimeUtil.timeRange(b.startMillis, b.endMillis) : DateTimeUtil.dateTime(b.startMillis));
            TextView pill = row.findViewById(R.id.tvStatus);
            if (booked) StatusPill.set(pill, "Booked", StatusPill.Tone.RED);
            else StatusPill.forStatus(pill, b.status);
            container.addView(row);
        }
    }

    private void applyRoleStyle() {
        int accent = getColor(policy.accentColorRes());
        cardReminder.setCardBackgroundColor(getColor(policy.lightColorRes()));
        cardReminder.setStrokeColor(accent);
        tvReminderLabel.setTextColor(accent);
        tvReminderRoom.setTextColor(getColor(policy.darkColorRes()));
        tvReminderTime.setTextColor(getColor(policy.darkColorRes()));
        tintPrimary((android.widget.Button) findViewById(R.id.btnFindRoom));

        setVisible(managerSection, isManager);
        setVisible(cardRequests, isManager);
        setVisible(findViewById(R.id.btnFindRoom), !isManager);
        lblUpcoming.setText(isManager ? "My upcoming bookings" : "Upcoming bookings");
        lblCountA.setText(isManager ? "Booked now" : "Pending");
        lblCountB.setText(isManager ? "Vacant now" : "Approved");
        lblCountC.setText(isManager ? "Requests" : "Rejected");
    }

    private void bindViews() {
        tvGreeting = findViewById(R.id.tvGreeting);
        tvDate = findViewById(R.id.tvDate);
        cardReminder = findViewById(R.id.cardReminder);
        tvReminderLabel = findViewById(R.id.tvReminderLabel);
        tvReminderRoom = findViewById(R.id.tvReminderRoom);
        tvReminderTime = findViewById(R.id.tvReminderTime);
        tvEmptyReminder = findViewById(R.id.tvEmptyReminder);

        // Each counter is an <include> of view_counter.xml, so look inside each one
        View a = findViewById(R.id.counterA);
        View b = findViewById(R.id.counterB);
        View c = findViewById(R.id.counterC);
        tvCountA = a.findViewById(R.id.tvCount); lblCountA = a.findViewById(R.id.lblCount);
        tvCountB = b.findViewById(R.id.tvCount); lblCountB = b.findViewById(R.id.lblCount);
        tvCountC = c.findViewById(R.id.tvCount); lblCountC = c.findViewById(R.id.lblCount);

        cardRequests = findViewById(R.id.cardRequests);
        tvRequestsTitle = findViewById(R.id.tvRequestsTitle);
        tvRequestsSub = findViewById(R.id.tvRequestsSub);
        listUpcoming = findViewById(R.id.listUpcoming);
        listToday = findViewById(R.id.listToday);
        managerSection = findViewById(R.id.managerSection);
        lblUpcoming = findViewById(R.id.lblUpcoming);
    }
}
