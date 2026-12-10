package com.example.sharedoffice.ui;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sharedoffice.R;
import com.example.sharedoffice.model.Booking;
import com.example.sharedoffice.model.Result;
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.util.DateTimeUtil;
import com.google.android.material.button.MaterialButtonToggleGroup;

/** Manager only: approve or reject booking requests and cancellation requests. */
public class RequestsActivity extends BaseActivity implements RequestAdapter.Listener {
    private RequestAdapter adapter;
    private TextView tvEmpty;
    private boolean cancellationMode = false;

    @Override
    protected Role requiredRole() { return Role.MANAGER; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!authorized) return;
        setContentView(R.layout.activity_requests);
        setupHeader("Requests");
        setupBottomNav(R.id.nav_requests);

        tvEmpty = findViewById(R.id.tvEmpty);
        adapter = new RequestAdapter(this);
        RecyclerView list = findViewById(R.id.recycler);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        MaterialButtonToggleGroup toggle = findViewById(R.id.toggle);
        toggle.check(R.id.btnTabBooking);
        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            cancellationMode = checkedId == R.id.btnTabCancellation;
            adapter.setCancellationMode(cancellationMode);
            load();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (authorized) load();
    }

    private void load() {
        final boolean mode = cancellationMode;
        async(() -> mode ? app.bookings.getPendingCancellations(user) : app.bookings.getPendingBookings(user),
                list -> {
                    if (list == null) { toastError(); return; }
                    if (mode != cancellationMode) return;      // tab changed while loading
                    adapter.submit(list);
                    setVisible(tvEmpty, list.isEmpty());
                    tvEmpty.setText(mode ? "No cancellation requests." : "No booking requests.");
                });
    }

    // ------------------------------------------------------------------ approve

    @Override
    public void onApprove(Booking b) {
        final boolean mode = cancellationMode;
        async(() -> mode ? app.bookings.resolveCancellation(user, b, true)
                         : app.bookings.approveBooking(user, b.id), (Result<Booking> r) -> {
            if (r == null) { toastError(); return; }
            if (r.ok) {
                showInfo(mode ? "Cancellation approved" : "Approve booking successful", details(b));
            } else {
                showInfo("Can't approve", r.message);       // e.g. the slot was taken meanwhile
            }
            load();
        });
    }

    // ------------------------------------------------------------------ reject (with confirmation)

    @Override
    public void onReject(Booking b) {
        final boolean mode = cancellationMode;
        new AlertDialog.Builder(this)
                .setTitle(mode ? "Reject cancellation?" : "Reject booking?")
                .setMessage("Booked by: " + b.userName + " (Employee)\n" + details(b))
                .setNegativeButton("Close", null)
                .setPositiveButton("Yes, reject", (d, w) ->
                        async(() -> mode ? app.bookings.resolveCancellation(user, b, false)
                                         : app.bookings.rejectBooking(user, b.id), (Result<Booking> r) -> {
                            if (r == null) { toastError(); return; }
                            toast(r.message);
                            load();
                        }))
                .show();
    }

    private String details(Booking b) {
        return b.roomName + "\n" + DateTimeUtil.dateTimeRange(b.startMillis, b.endMillis);
    }

    private void showInfo(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Close", null)
                .show();
    }
}
