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

import com.example.cinama_booking.util.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SessionManager session = ((HomeActivity) requireActivity()).getSessionManager();

        TextView tvName  = view.findViewById(R.id.tvProfileName);
        TextView tvEmail = view.findViewById(R.id.tvProfileEmail);
        TextView tvPhone = view.findViewById(R.id.tvProfilePhone);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);

        bindProfile(view, session);

        // ── Chỉnh sửa hồ sơ ──────────────────────────────────────────────────
        view.findViewById(R.id.menuEdit).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), EditProfileActivity.class)));

        // ── Lịch sử đặt vé ───────────────────────────────────────────────────
        view.findViewById(R.id.menuHistory).setOnClickListener(v -> {
            BottomNavigationView nav = requireActivity().findViewById(R.id.bottom_nav);
            nav.setSelectedItemId(R.id.nav_tickets);
        });

        // ── Thông báo ─────────────────────────────────────────────────────────
        view.findViewById(R.id.menuNotifications).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), NotificationsActivity.class)));

        // ── Trợ giúp ─────────────────────────────────────────────────────────
        view.findViewById(R.id.menuHelp).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), HelpActivity.class)));

        // ── Đăng xuất ────────────────────────────────────────────────────────
        btnLogout.setOnClickListener(v ->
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

    @Override
    public void onResume() {
        super.onResume();
        // Làm mới thông tin sau khi chỉnh sửa hồ sơ
        if (getView() != null) {
            SessionManager session = ((HomeActivity) requireActivity()).getSessionManager();
            bindProfile(getView(), session);
        }
    }

    private void bindProfile(View view, SessionManager session) {
        TextView tvName  = view.findViewById(R.id.tvProfileName);
        TextView tvEmail = view.findViewById(R.id.tvProfileEmail);
        TextView tvPhone = view.findViewById(R.id.tvProfilePhone);
        TextView tvBalance = view.findViewById(R.id.tvProfileBalance);
        android.widget.ImageView ivAvatar = view.findViewById(R.id.ivProfileAvatar);

        tvName.setText(session.getName());
        // Hiển thị username @ email
        String emailDisplay = session.getUsername().isEmpty()
                ? session.getEmail()
                : "@" + session.getUsername()
                  + (session.getEmail().isEmpty() ? "" : "  ·  " + session.getEmail());
        tvEmail.setText(emailDisplay);
        String phone = session.getPhone();
        tvPhone.setText(phone.isEmpty() ? "—" : phone);

        if (tvBalance != null) {
            int balance = session.getMyBalance();
            java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
            tvBalance.setText("Số dư: " + df.format(balance) + " đ");
        }

        if (ivAvatar != null) {
            ivAvatar.setImageResource(session.getMyAvatarResId());
        }
    }
}
