package com.example.cinama_booking;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.cinama_booking.util.MovieRepository;
import com.example.cinama_booking.util.SessionManager;

public class AdminHomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SessionManager session = ((AdminActivity) requireActivity()).getSessionManager();

        // Welcome text
        TextView tvWelcome = view.findViewById(R.id.tvAdminWelcome);
        tvWelcome.setText("Xin chào, " + session.getName());

        // Stats
        TextView tvMovies = view.findViewById(R.id.tvTotalMovies);
        TextView tvUsers = view.findViewById(R.id.tvTotalUsers);
        TextView tvTickets = view.findViewById(R.id.tvTotalTickets);
        TextView tvNowShowing = view.findViewById(R.id.tvNowShowing);

        tvMovies.setText(String.valueOf(MovieRepository.getAllMovies().size()));
        tvUsers.setText(String.valueOf(session.getTotalUsers()));
        tvTickets.setText(String.valueOf(session.getTotalTickets()));
        tvNowShowing.setText(String.valueOf(MovieRepository.getNowShowingCount()));

        // Quick actions
        view.findViewById(R.id.quickAddMovie).setOnClickListener(v -> {
            AdminActivity admin = (AdminActivity) requireActivity();
            admin.navigateTo(R.id.admin_nav_movies);
        });

        view.findViewById(R.id.quickViewUsers).setOnClickListener(v -> {
            AdminActivity admin = (AdminActivity) requireActivity();
            admin.navigateTo(R.id.admin_nav_users);
        });

        view.findViewById(R.id.quickLogout).setOnClickListener(v ->
                new AlertDialog.Builder(requireContext(), R.style.Theme_Cinama_booking_Dialog)
                        .setMessage(R.string.logout_confirm)
                        .setPositiveButton(R.string.yes, (d, w) -> {
                            session.logout();
                            Intent intent = new Intent(requireContext(), LoginActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            requireActivity().finish();
                        })
                        .setNegativeButton(R.string.no, null)
                        .show());
    }
}
