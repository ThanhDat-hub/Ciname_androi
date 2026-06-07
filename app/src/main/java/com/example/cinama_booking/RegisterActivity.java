package com.example.cinama_booking;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.cinama_booking.util.SessionManager;
import com.example.cinama_booking.util.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        sessionManager = new SessionManager(this);
        setContentView(R.layout.activity_register);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextInputEditText etUsername = findViewById(R.id.etUsername);
        TextInputEditText etFullName = findViewById(R.id.etFullName);
        TextInputEditText etEmail = findViewById(R.id.etEmail);
        TextInputEditText etPhone = findViewById(R.id.etPhone);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        TextInputEditText etConfirmPassword = findViewById(R.id.etConfirmPassword);
        MaterialButton btnRegister = findViewById(R.id.btnRegister);
        TextView tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> {
            String username = textOf(etUsername);
            String name = textOf(etFullName);
            String email = textOf(etEmail);
            String phone = textOf(etPhone);
            String password = textOf(etPassword);
            String confirm = textOf(etConfirmPassword);

            if (username.isEmpty() || name.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
                return;
            }
            if (name.matches(".*\\d.*")) {
                Toast.makeText(this, "Tên không được chứa chữ số!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!ValidationUtils.isValidUsername(username)) {
                Toast.makeText(this, R.string.error_invalid_username, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!ValidationUtils.isValidEmail(email)) {
                Toast.makeText(this, R.string.error_invalid_email, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!ValidationUtils.isValidPassword(password)) {
                Toast.makeText(this, R.string.error_password_short, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!password.equals(confirm)) {
                Toast.makeText(this, R.string.error_password_mismatch, Toast.LENGTH_SHORT).show();
                return;
            }
            if (sessionManager.isPhoneExists(phone)) {
                Toast.makeText(this, "Số điện thoại đã được đăng ký!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!phone.matches("\\d+")) {
                Toast.makeText(this, "Số điện thoại chỉ được chứa chữ số!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!phone.matches("0\\d{9}")) {
                Toast.makeText(this, "Số điện thoại phải bắt đầu bằng số 0 và có đúng 10 chữ số!", Toast.LENGTH_SHORT).show();
                return;
            }

            int regResult = sessionManager.registerUser(username, email, password, name, phone);
            if (regResult == -1) {
                Toast.makeText(this, R.string.error_username_exists, Toast.LENGTH_SHORT).show();
                return;
            }
            if (regResult == -2) {
                Toast.makeText(this, R.string.error_email_exists, Toast.LENGTH_SHORT).show();
                return;
            }
            if (regResult != 1) {
                Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
                return;
            }
            sessionManager.loginUser(username, password);
            Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        tvLogin.setOnClickListener(v -> finish());
    }

    private static String textOf(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
}
