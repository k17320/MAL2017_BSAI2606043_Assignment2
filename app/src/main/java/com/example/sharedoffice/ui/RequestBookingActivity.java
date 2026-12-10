package com.example.sharedoffice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;

import com.example.sharedoffice.R;
import com.example.sharedoffice.model.BookingOutcome;
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.model.Room;
import com.example.sharedoffice.model.User;
import com.example.sharedoffice.util.DateTimeUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Employee: "Request booking" (submit request, becomes Pending).
 * Manager:  "Book room" (confirm booking, approved at once) with a "Book for" choice.
 * roomId == -1 means the manager opened it from the Book tab and picks the room here.
 */
public class RequestBookingActivity extends BaseActivity {
    public static final String EXTRA_ROOM_ID = "room_id";
    public static final String EXTRA_ROOM_NAME = "room_name";
    public static final String EXTRA_START = "start";
    public static final String EXTRA_END = "end";

    private long roomId = -1;
    private long start, end;

    private TextView tvRoomName, tvSlotDate, tvSlotTime, tvSlotLabel, tvError;
    private Spinner spRoom, spBookFor;
    private View bookForSection;
    private Button btnSubmit;
    private ImageView ivRoomPhoto;

    private final List<Room> rooms = new ArrayList<>();
    private final List<User> bookForUsers = new ArrayList<>();   // index 0 = the manager (Myself)

    private final ActivityResultLauncher<Intent> conflictLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::onConflictResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!authorized) return;
        setContentView(R.layout.activity_request_booking);
        setupHeader(policy.requestTitle());

        if (role == Role.MANAGER) setupBottomNav(R.id.nav_book);
        else findViewById(R.id.bottomNav).setVisibility(View.GONE);

        tvRoomName = findViewById(R.id.tvRoomName);
        tvSlotDate = findViewById(R.id.tvSlotDate);
        tvSlotTime = findViewById(R.id.tvSlotTime);
        tvSlotLabel = findViewById(R.id.tvSlotLabel);
        tvError = findViewById(R.id.tvError);
        spRoom = findViewById(R.id.spRoom);
        spBookFor = findViewById(R.id.spBookFor);
        bookForSection = findViewById(R.id.bookForSection);
        btnSubmit = findViewById(R.id.btnSubmit);
        ivRoomPhoto = findViewById(R.id.ivRoomPhoto);
        tintPrimary(btnSubmit);
        btnSubmit.setText(policy.submitLabel());

        Intent in = getIntent();
        roomId = in.getLongExtra(EXTRA_ROOM_ID, -1);
        long defaultStart = DateTimeUtil.nextHour(System.currentTimeMillis());
        start = savedInstanceState != null ? savedInstanceState.getLong(EXTRA_START)
                : in.getLongExtra(EXTRA_START, defaultStart);
        end = savedInstanceState != null ? savedInstanceState.getLong(EXTRA_END)
                : in.getLongExtra(EXTRA_END, start + DateTimeUtil.HOUR);

        if (roomId != -1) {
            String roomName = in.getStringExtra(EXTRA_ROOM_NAME);
            tvRoomName.setText(roomName);
            RoomPhotos.bind(ivRoomPhoto, roomName);
            tvSlotLabel.setText("From your search");
        } else {
            tvRoomName.setText("Choose a room");
            spRoom.setVisibility(View.VISIBLE);
            RoomPhotos.bind(ivRoomPhoto, null);
            // Manager picked a different room in the list: show that room's photo
            spRoom.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    if (pos >= 0 && pos < rooms.size()) RoomPhotos.bind(ivRoomPhoto, rooms.get(pos).name);
                }
                @Override public void onNothingSelected(AdapterView<?> parent) { }
            });
            tvSlotLabel.setText("Date and time");
            loadRooms();
        }

        if (policy.canBookForOthers()) {
            bookForSection.setVisibility(View.VISIBLE);
            loadBookFor();
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());
        findViewById(R.id.btnChange).setOnClickListener(v -> changeSlot());
        btnSubmit.setOnClickListener(v -> submit());
        updateSlot();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putLong(EXTRA_START, start);
        out.putLong(EXTRA_END, end);
    }

    // ------------------------------------------------------------------ slot

    /** Date, then start time, then end time. */
    private void changeSlot() {
        Pickers.date(this, start, withDate ->
                Pickers.time(this, "Start time", withDate, newStart -> {
                    long duration = Math.max(DateTimeUtil.HOUR, end - start);
                    start = newStart;
                    Pickers.time(this, "End time", newStart + duration, newEnd -> {
                        end = newEnd;
                        updateSlot();
                    });
                    end = newStart + duration;
                    updateSlot();
                }));
    }

    private void updateSlot() {
        tvSlotDate.setText(DateTimeUtil.fullDate(start));
        tvSlotTime.setText(DateTimeUtil.timeRange(start, end));
        tvError.setVisibility(View.GONE);
    }

    // ------------------------------------------------------------------ spinners

    private void loadRooms() {
        async(() -> app.bookings.getAllRooms(), list -> {
            if (list == null) { toastError(); return; }
            rooms.clear();
            rooms.addAll(list);
            List<String> names = new ArrayList<>();
            for (Room r : rooms) names.add(r.name + " (seats " + r.seats + ")");
            spRoom.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));
        });
    }

    private void loadBookFor() {
        async(() -> app.bookings.getEmployees(user), employees -> {
            if (employees == null) { toastError(); return; }
            bookForUsers.clear();
            bookForUsers.add(user);
            bookForUsers.addAll(employees);
            List<String> names = new ArrayList<>();
            names.add("Myself");
            for (User u : employees) names.add(u.name + " (Employee)");
            spBookFor.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));
        });
    }

    // ------------------------------------------------------------------ submit

    private void submit() {
        final long room = roomId != -1 ? roomId : selectedRoomId();
        if (room <= 0) {
            showError("Choose a room first.");
            return;
        }
        final long targetUser = selectedTargetUserId();
        btnSubmit.setEnabled(false);

        async(() -> app.bookings.requestBooking(user, targetUser, room, start, end), outcome -> {
            btnSubmit.setEnabled(true);
            if (outcome == null) { toastError(); return; }
            handle(outcome);
        });
    }

    private long selectedRoomId() {
        int pos = spRoom.getSelectedItemPosition();
        return (pos >= 0 && pos < rooms.size()) ? rooms.get(pos).id : -1;
    }

    private long selectedTargetUserId() {
        int pos = spBookFor.getSelectedItemPosition();
        return (pos >= 0 && pos < bookForUsers.size()) ? bookForUsers.get(pos).id : user.id;
    }

    private void handle(BookingOutcome outcome) {
        switch (outcome.type) {
            case INVALID:
                showError(outcome.title);
                break;
            case CONFLICT:
                Intent i = new Intent(this, BookingConflictActivity.class);
                i.putExtra(BookingConflictActivity.EXTRA_TITLE, outcome.title);
                i.putExtra(BookingConflictActivity.EXTRA_HINT, outcome.hint);
                i.putExtra(BookingConflictActivity.EXTRA_START, outcome.suggestedStart);
                i.putExtra(BookingConflictActivity.EXTRA_END, outcome.suggestedEnd);
                conflictLauncher.launch(i);
                break;
            case CREATED:
                onCreated(outcome);
                break;
        }
    }

    private void onCreated(BookingOutcome outcome) {
        if (role == Role.EMPLOYEE) {
            Intent i = new Intent(this, RequestSentActivity.class);
            i.putExtra(RequestSentActivity.EXTRA_ROOM, outcome.booking.roomName);
            i.putExtra(RequestSentActivity.EXTRA_START, outcome.booking.startMillis);
            i.putExtra(RequestSentActivity.EXTRA_END, outcome.booking.endMillis);
            startActivity(i);
            finish();
        } else {
            new AlertDialog.Builder(this)
                    .setTitle("Booking confirmed")
                    .setMessage(outcome.booking.roomName + "\n"
                            + DateTimeUtil.dateTimeRange(outcome.booking.startMillis, outcome.booking.endMillis)
                            + "\nBooked for: " + outcome.booking.userName)
                    .setCancelable(false)
                    .setPositiveButton("Done", (d, w) -> finish())
                    .show();
        }
    }

    private void onConflictResult(ActivityResult result) {
        Intent data = result.getData();
        if (result.getResultCode() == RESULT_OK && data != null) {
            start = data.getLongExtra(BookingConflictActivity.EXTRA_START, start);
            end = data.getLongExtra(BookingConflictActivity.EXTRA_END, end);
            updateSlot();                                   // user presses Submit again to confirm
        } else if (result.getResultCode() == BookingConflictActivity.RESULT_CHOOSE_ROOM && roomId != -1) {
            finish();                                       // back to the room list
        }
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }
}
