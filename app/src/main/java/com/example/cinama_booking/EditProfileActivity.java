package com.example.cinama_booking;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.cinama_booking.util.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class EditProfileActivity extends AppCompatActivity {

    private SessionManager session;
    private String selectedAvatarName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);
        session = new SessionManager(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView ivAvatar = findViewById(R.id.ivEditAvatar);
        TextInputEditText etName = findViewById(R.id.etEditName);
        TextInputEditText etPhone = findViewById(R.id.etEditPhone);
        TextInputEditText etPassword = findViewById(R.id.etEditPassword);
        MaterialButton btnSave = findViewById(R.id.btnSaveProfile);

        // Điền thông tin hiện tại
        etName.setText(session.getName());
        etPhone.setText(session.getPhone());
        selectedAvatarName = session.getMyAvatarName();
        if (ivAvatar != null) {
            ivAvatar.setImageResource(session.getMyAvatarResId());
            ivAvatar.setOnClickListener(v -> showAvatarPickerDialog(ivAvatar));
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String name = textOf(etName);
            String phone = textOf(etPhone);
            String password = textOf(etPassword);

            if (name.isEmpty()) {
                Toast.makeText(this, R.string.error_name_empty, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!password.isEmpty() && password.length() < 6) {
                Toast.makeText(this, R.string.error_password_short, Toast.LENGTH_SHORT).show();
                return;
            }

            session.updateProfile(name, phone, password.isEmpty() ? null : password, selectedAvatarName);
            Toast.makeText(this, R.string.profile_updated, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void showAvatarPickerDialog(ImageView ivAvatar) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_avatar_picker, null);
        AlertDialog dialog = new AlertDialog.Builder(this, R.style.Theme_Cinama_booking_Dialog)
                .setView(dialogView)
                .create();

        dialog.show();

        int[] ids = {
                R.id.ivPickerAvt1, R.id.ivPickerAvt2, R.id.ivPickerAvt3,
                R.id.ivPickerAvt4, R.id.ivPickerAvt5, R.id.ivPickerAvt6
        };

        for (int i = 0; i < ids.length; i++) {
            final int index = i + 1;
            View view = dialogView.findViewById(ids[i]);
            if (view != null) {
                view.setOnClickListener(v -> {
                    selectedAvatarName = "avatar_" + index;
                    ivAvatar.setImageResource(session.getAvatarResId(selectedAvatarName));
                    dialog.dismiss();
                });
            }
        }
    }

    private static String textOf(TextInputEditText e) {
        return e.getText() != null ? e.getText().toString().trim() : "";
    }
}
