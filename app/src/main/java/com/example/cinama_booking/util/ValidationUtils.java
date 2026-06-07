package com.example.cinama_booking.util;

import android.util.Patterns;

public final class ValidationUtils {
    private ValidationUtils() {
    }

    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /** Username: 3–20 ký tự, chỉ chữ cái, số và dấu gạch dưới */
    public static boolean isValidUsername(String username) {
        return username != null && username.trim().matches("[a-zA-Z0-9_]{3,20}");
    }
}
