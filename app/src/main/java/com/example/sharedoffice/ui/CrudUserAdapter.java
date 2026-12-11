package com.example.sharedoffice.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sharedoffice.R;
import com.example.sharedoffice.crud.CrudUser;

import java.util.ArrayList;
import java.util.List;

/** List of CRUD test users. Passwords are never show. */
public class CrudUserAdapter extends RecyclerView.Adapter<CrudUserAdapter.VH> {
    public interface Listener {
        void onEdit(CrudUser user);
        void onDelete(CrudUser user);
    }

    private final Listener listener;
    private List<CrudUser> items = new ArrayList<>();

    public CrudUserAdapter(Listener listener) { this.listener = listener; }

    public void submit(List<CrudUser> users) {
        items = users;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_crud_user, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CrudUser u = items.get(position);
        h.name.setText(u.fullName());
        h.username.setText("@" + u.username);
        h.contact.setText(u.email + "  |  " + u.contact);
        h.id.setText(u.id.isEmpty() ? "ID: not sent by the server" : "ID: " + u.id);
        StatusPill.set(h.type, u.usertype, StatusPill.Tone.GREY);
        h.edit.setOnClickListener(v -> listener.onEdit(u));
        h.delete.setOnClickListener(v -> listener.onDelete(u));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView name, username, contact, id, type;
        final View edit, delete;
        VH(@NonNull View v) {
            super(v);
            name = v.findViewById(R.id.tvName);
            username = v.findViewById(R.id.tvUsername);
            contact = v.findViewById(R.id.tvContact);
            id = v.findViewById(R.id.tvId);
            type = v.findViewById(R.id.tvType);
            edit = v.findViewById(R.id.btnEdit);
            delete = v.findViewById(R.id.btnDelete);
        }
    }
}
