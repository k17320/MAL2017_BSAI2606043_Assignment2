package com.example.sharedoffice.ui;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sharedoffice.R;
import com.example.sharedoffice.model.Booking;
import com.example.sharedoffice.service.BookingService;
import com.example.sharedoffice.util.DateTimeUtil;

/** "My bookings" for both roles, with the cancel confirmation step. */
public class MyBookingsActivity extends BaseActivity implements BookingAdapter.Listener {
    private BookingAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!authorized) return;
        setContentView(R.layout.activity_my_bookings);
        setupHeader("My bookings");
        setupBottomNav(R.id.nav_my_bookings);

        tvEmpty = findViewById(R.id.tvEmpty);
        adapter = new BookingAdapter(role, this);
        RecyclerView list = findViewById(R.id.recycler);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (authorized) load();
    }

    private void load() {
        async(() -> app.bookings.getMyBookings(user), bookings -> {
            if (bookings == null) { toastError(); return; }
            adapter.submit(bookings);
            setVisible(tvEmpty, bookings.isEmpty());
        });
    }

    /** Step 1: ask. Booking is only cancelled / requested after the person confirms. */
    @Override
    public void onCancelClicked(Booking b) {
        boolean needsApproval = BookingService.needsApproval(role, b);
        String when = DateTimeUtil.dateTimeRange(b.startMillis, b.endMillis);
        new AlertDialog.Builder(this)
                .setTitle(needsApproval ? "Request cancellation?" : "Cancel this booking?")
                .setMessage(b.roomName + "\n" + when + "\n\n"
                        + (needsApproval
                        ? "Your manager must approve this. It stays active until then."
                        : "Booking will be cancelled straight away."))
                .setNegativeButton("Keep booking", null)
                .setPositiveButton(needsApproval ? "Send request" : "Yes, cancel", (d, w) -> doCancel(b))
                .show();
    }

    /** Step 2: do it on the worker thread, then refresh the list. */
    private void doCancel(Booking b) {
        async(() -> app.bookings.cancelBooking(user, b.id), result -> {
            if (result == null) { toastError(); return; }
            toast(result.message);
            load();
        });
    }
}
