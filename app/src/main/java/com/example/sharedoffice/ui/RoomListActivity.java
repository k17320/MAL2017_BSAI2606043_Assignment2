package com.example.sharedoffice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sharedoffice.R;
import com.example.sharedoffice.model.RoomSlot;
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.util.DateTimeUtil;

/**
 * Employee: "Available rooms" (only vacant rooms for the chosen date and time).
 * Manager:  "Room status" (all 7 rooms, Booked or Vacant).
 */
public class RoomListActivity extends BaseActivity implements RoomAdapter.Listener {
    private static final String STATE_START = "start";
    private static final String STATE_END = "end";

    private long start, end;
    private TextView tvSlot, tvSubtitle, tvEmpty;
    private RoomAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!authorized) return;
        setContentView(R.layout.activity_room_list);
        setupHeader(policy.roomsTitle());
        setupBottomNav(R.id.nav_rooms);

        if (savedInstanceState != null) {            // survives rotation
            start = savedInstanceState.getLong(STATE_START);
            end = savedInstanceState.getLong(STATE_END);
        } else {
            start = DateTimeUtil.nextHour(System.currentTimeMillis());
            end = start + DateTimeUtil.HOUR;
        }

        tvSlot = findViewById(R.id.tvSlot);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvSubtitle.setText(role == Role.EMPLOYEE ? "Showing only available rooms" : "Status for the selected time");

        adapter = new RoomAdapter(role == Role.MANAGER, this);
        RecyclerView list = findViewById(R.id.recycler);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        findViewById(R.id.btnChange).setOnClickListener(v -> changeSlot());
        updateSlotText();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (authorized) load();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putLong(STATE_START, start);
        out.putLong(STATE_END, end);
    }

    private void changeSlot() {
        Pickers.date(this, start, withDate ->
                Pickers.time(this, "Start time", withDate, newStart -> {
                    start = newStart;
                    end = newStart + DateTimeUtil.HOUR;
                    updateSlotText();
                    load();
                }));
    }

    private void updateSlotText() {
        tvSlot.setText(DateTimeUtil.dateTime(start) + " - " + DateTimeUtil.time(end));
    }

    private void load() {
        final long s = start;
        final long e = end;
        async(() -> app.bookings.getRoomSlots(role, s, e), slots -> {
            if (slots == null) { toastError(); return; }
            if (s != start) return;                  // an older request finished late
            adapter.submit(slots);
            setVisible(tvEmpty, slots.isEmpty());
            tvEmpty.setText("No rooms are available for this time. Try another time.");
        });
    }

    @Override
    public void onRoomClicked(RoomSlot slot) {
        if (slot.booking == null) {
            Intent i = new Intent(this, RequestBookingActivity.class);
            i.putExtra(RequestBookingActivity.EXTRA_ROOM_ID, slot.room.id);
            i.putExtra(RequestBookingActivity.EXTRA_ROOM_NAME, slot.room.name);
            i.putExtra(RequestBookingActivity.EXTRA_START, start);
            i.putExtra(RequestBookingActivity.EXTRA_END, end);
            startActivity(i);
        } else {
            // Only managers ever receive booked rooms, so only they can see who booked it.
            new AlertDialog.Builder(this)
                    .setTitle(slot.room.name + " is booked")
                    .setMessage("Booked by: " + slot.booking.userName + "\n"
                            + DateTimeUtil.dateTimeRange(slot.booking.startMillis, slot.booking.endMillis))
                    .setPositiveButton("Close", null)
                    .show();
        }
    }
}
