package com.example.sharedoffice.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sharedoffice.R;
import com.example.sharedoffice.model.Booking;
import com.example.sharedoffice.util.DateTimeUtil;

import java.util.ArrayList;
import java.util.List;

/** Manager's request cards (booking requests or cancellation requests) with Approve / Reject. */
public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.VH> {
    public interface Listener {
        void onApprove(Booking booking);
        void onReject(Booking booking);
    }

    private final Listener listener;
    private List<Booking> items = new ArrayList<>();
    private boolean cancellationMode = false;

    public RequestAdapter(Listener listener) { this.listener = listener; }

    public void setCancellationMode(boolean mode) { cancellationMode = mode; }

    public void submit(List<Booking> bookings) {
        items = bookings;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_request, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Booking b = items.get(position);
        h.who.setText(b.userName + " (Employee)");
        h.kind.setText(cancellationMode ? "Wants to cancel this booking" : "Booking request");
        h.room.setText(b.roomName);
        h.time.setText(DateTimeUtil.dateTimeRange(b.startMillis, b.endMillis));
        h.approve.setOnClickListener(v -> listener.onApprove(b));
        h.reject.setOnClickListener(v -> listener.onReject(b));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView who, kind, room, time;
        final Button approve, reject;
        VH(@NonNull View v) {
            super(v);
            who = v.findViewById(R.id.tvWho);
            kind = v.findViewById(R.id.tvKind);
            room = v.findViewById(R.id.tvRoom);
            time = v.findViewById(R.id.tvTime);
            approve = v.findViewById(R.id.btnApprove);
            reject = v.findViewById(R.id.btnReject);
        }
    }
}
