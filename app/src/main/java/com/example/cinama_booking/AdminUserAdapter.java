package com.example.cinama_booking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinama_booking.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.VH> {

    public interface OnDeleteListener {
        void onDelete(SessionManager.UserData user);
    }

    private final List<SessionManager.UserData> users = new ArrayList<>();
    private OnDeleteListener listener;

    public void setUsers(List<SessionManager.UserData> list) {
        users.clear();
        users.addAll(list);
        notifyDataSetChanged();
    }

    public void setOnDeleteListener(OnDeleteListener l) {
        this.listener = l;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_user, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        SessionManager.UserData u = users.get(pos);
        h.tvUsername.setText("@" + u.username);
        h.tvFullName.setText(u.name);
        h.tvEmail.setText(u.email.isEmpty() ? "" : u.email);

        boolean isAdmin = SessionManager.ROLE_ADMIN.equals(u.role);
        h.tvRoleBadge.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        if (isAdmin) h.tvRoleBadge.setText("ADMIN");

        h.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(u);
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvUsername, tvFullName, tvEmail, tvRoleBadge;
        ImageView btnDelete;

        VH(View v) {
            super(v);
            tvUsername = v.findViewById(R.id.tvUserName);
            tvFullName = v.findViewById(R.id.tvUserFullName);
            tvEmail = v.findViewById(R.id.tvUserEmail);
            tvRoleBadge = v.findViewById(R.id.tvUserRoleBadge);
            btnDelete = v.findViewById(R.id.btnDeleteUser);
        }
    }
}
