package com.example.sharedoffice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.example.sharedoffice.R;
import com.example.sharedoffice.util.DateTimeUtil;

/** "Request sent": confirmation after an employee submits a booking request. */
public class RequestSentActivity extends BaseActivity {
    public static final String EXTRA_ROOM = "room";
    public static final String EXTRA_START = "start";
    public static final String EXTRA_END = "end";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!authorized) return;
        setContentView(R.layout.activity_request_sent);
        setupHeader("Request sent");

        Intent in = getIntent();
        long start = in.getLongExtra(EXTRA_START, 0);
        long end = in.getLongExtra(EXTRA_END, 0);
        ((TextView) findViewById(R.id.tvRoom)).setText(in.getStringExtra(EXTRA_ROOM));
        ((TextView) findViewById(R.id.tvTime)).setText(DateTimeUtil.dateTimeRange(start, end));
        StatusPill.set(findViewById(R.id.tvStatus), "Pending", StatusPill.Tone.AMBER);

        Button view = findViewById(R.id.btnViewBookings);
        tintPrimary(view);
        view.setOnClickListener(v -> {
            Intent home = new Intent(this, DashboardActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivities(new Intent[]{home, new Intent(this, MyBookingsActivity.class)});
            finish();
        });
    }
}
