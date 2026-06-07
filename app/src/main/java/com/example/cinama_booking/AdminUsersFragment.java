package com.example.cinama_booking;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinama_booking.util.SessionManager;

public class AdminUsersFragment extends Fragment {

    private AdminUserAdapter adapter;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_users, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        session = ((AdminActivity) requireActivity()).getSessionManager();

        RecyclerView rv = view.findViewById(R.id.rvAdminUsers);
        adapter = new AdminUserAdapter();
        adapter.setUsers(session.getAllUsers());
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        adapter.setOnDeleteListener(user -> {
            if (user.username.equals(session.getUsername())) {
                Toast.makeText(requireContext(), R.string.cannot_delete_self, Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(requireContext(), R.style.Theme_Cinama_booking_Dialog)
                    .setTitle("Xóa người dùng")
                    .setMessage(getString(R.string.admin_delete_user_confirm) + "\n@" + user.username)
                    .setPositiveButton("Xóa", (d, w) -> {
                        session.deleteUser(user.username);
                        adapter.setUsers(session.getAllUsers());
                        Toast.makeText(requireContext(), R.string.admin_user_deleted, Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });
    }
}
