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
import com.example.sharedoffice.model.Role;
import com.example.sharedoffice.service.BookingService;
import com.example.sharedoffice.util.DateTimeUtil;

import java.util.ArrayList;
import java.util.List;

/** "My bookings" list: room, time, status pill and a Cancel / Request cancel button. */
public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.VH> {
    public interface Listener { void onCancelClicked(Booking booking); }

    private final Role role;
    private final Listener listener;
    private List<Booking> items = new ArrayList<>();

    public BookingAdapter(Role role, Listener listener) {
        this.role = role;
        this.listener = listener;
    }

    public void submit(List<Booking> bookings) {
        items = bookings;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Booking b = items.get(position);
        h.room.setText(b.roomName);
        h.time.setText(DateTimeUtil.dateTimeRange(b.startMillis, b.endMillis));
        StatusPill.forBooking(h.status, b);

        boolean canCancel = BookingService.canCancel(b, System.currentTimeMillis());
        h.action.setVisibility(canCancel ? View.VISIBLE : View.GONE);
        h.action.setText(BookingService.needsApproval(role, b) ? "Request cancel" : "Cancel");
        h.action.setOnClickListener(v -> listener.onCancelClicked(b));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView room, time, status;
        final Button action;
        VH(@NonNull View v) {
            super(v);
            room = v.findViewById(R.id.tvRoom);
            time = v.findViewById(R.id.tvTime);
            status = v.findViewById(R.id.tvStatus);
            action = v.findViewById(R.id.btnAction);
        }
    }
}
