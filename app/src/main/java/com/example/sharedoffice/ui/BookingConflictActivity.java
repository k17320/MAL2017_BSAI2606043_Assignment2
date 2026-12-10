package com.example.sharedoffice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.example.sharedoffice.R;
import com.example.sharedoffice.util.DateTimeUtil;

/** "Booking conflict": explains the clash, suggests another time or room, lets the user adjust. */
public class BookingConflictActivity extends BaseActivity {
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_HINT = "hint";
    public static final String EXTRA_START = "start";
    public static final String EXTRA_END = "end";
    public static final int RESULT_CHOOSE_ROOM = RESULT_FIRST_USER;

    private long start, end;
    private TextView tvDate, tvStart, tvEnd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!authorized) return;
        setContentView(R.layout.activity_booking_conflict);
        setupHeader("Booking conflict");

        Intent in = getIntent();
        ((TextView) findViewById(R.id.tvConflictTitle)).setText(in.getStringExtra(EXTRA_TITLE));
        ((TextView) findViewById(R.id.tvConflictHint)).setText(in.getStringExtra(EXTRA_HINT));

        start = savedInstanceState != null ? savedInstanceState.getLong(EXTRA_START) : in.getLongExtra(EXTRA_START, 0);
        end = savedInstanceState != null ? savedInstanceState.getLong(EXTRA_END) : in.getLongExtra(EXTRA_END, 0);

        tvDate = findViewById(R.id.tvDate);
        tvStart = findViewById(R.id.tvStartTime);
        tvEnd = findViewById(R.id.tvEndTime);
        Button useTimes = findViewById(R.id.btnUseTimes);
        tintPrimary(useTimes);

        tvDate.setOnClickListener(v -> Pickers.date(this, start, d -> {
            long duration = end - start;
            start = d;
            end = d + duration;
            update();
        }));
        tvStart.setOnClickListener(v -> Pickers.time(this, "Start time", start, s -> {
            long duration = Math.max(DateTimeUtil.HOUR, end - start);
            start = s;
            end = s + duration;
            update();
        }));
        tvEnd.setOnClickListener(v -> Pickers.time(this, "End time", start, e -> {
            end = e;
            update();
        }));

        useTimes.setOnClickListener(v -> {
            Intent out = new Intent();
            out.putExtra(EXTRA_START, start);
            out.putExtra(EXTRA_END, end);
            setResult(RESULT_OK, out);
            finish();
        });
        findViewById(R.id.btnOtherRoom).setOnClickListener(v -> {
            setResult(RESULT_CHOOSE_ROOM);
            finish();
        });
        update();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putLong(EXTRA_START, start);
        out.putLong(EXTRA_END, end);
    }

    private void update() {
        tvDate.setText(DateTimeUtil.fullDate(start));
        tvStart.setText(DateTimeUtil.time(start));
        tvEnd.setText(DateTimeUtil.time(end));
    }
}
