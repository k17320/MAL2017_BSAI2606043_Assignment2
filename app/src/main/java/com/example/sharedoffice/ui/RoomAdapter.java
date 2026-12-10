package com.example.sharedoffice.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sharedoffice.R;
import com.example.sharedoffice.model.RoomSlot;

import java.util.ArrayList;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.VH> {
    public interface Listener { void onRoomClicked(RoomSlot slot); }

    private final boolean managerView;
    private final Listener listener;
    private List<RoomSlot> items = new ArrayList<>();

    public RoomAdapter(boolean managerView, Listener listener) {
        this.managerView = managerView;
        this.listener = listener;
    }

    public void submit(List<RoomSlot> slots) {
        items = slots;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        RoomSlot slot = items.get(position);
        h.name.setText(slot.room.name);
        h.seats.setText("Seats " + slot.room.seats);
        if (slot.booking == null) {
            StatusPill.set(h.status, managerView ? "Vacant" : "Available", StatusPill.Tone.GREEN);
        } else {
            StatusPill.set(h.status, "Booked", StatusPill.Tone.RED);
        }
        h.itemView.setOnClickListener(v -> listener.onRoomClicked(slot));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView name, seats, status;
        VH(@NonNull View v) {
            super(v);
            name = v.findViewById(R.id.tvRoomName);
            seats = v.findViewById(R.id.tvSeats);
            status = v.findViewById(R.id.tvStatus);
        }
    }
}
