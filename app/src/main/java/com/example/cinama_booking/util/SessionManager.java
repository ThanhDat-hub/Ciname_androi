package com.example.cinama_booking.util;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class SessionManager {
    private static final String PREF_NAME = "cinema_booking_prefs";
    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_NAME = "name";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_ROLE = "role";
    private static final String KEY_USERS = "users";
    private static final String KEY_FAVORITES = "favorites";
    private static final String KEY_TICKETS = "tickets";
    private static final String KEY_SEEDED = "seeded_v4";
    private static final String KEY_BALANCE = "balance";
    private static final String KEY_AVATAR = "avatar_res_name";

    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";

    private final Context context;
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        seedDefaultAccounts();
        MovieRepository.init(context);
    }

    // ─── Seed tài khoản mẫu lần đầu khởi động ───────────────────────────────
    private void seedDefaultAccounts() {
        if (prefs.getBoolean(KEY_SEEDED, false)) return;
        try {
            JSONObject users = getUsersJson();

            // Admin mẫu
            JSONObject admin = new JSONObject();
            admin.put("password", "123456");
            admin.put("name", "admin");
            admin.put("email", "admin@cinema.com");
            admin.put("phone", "0900000001");
            admin.put("role", ROLE_ADMIN);
            admin.put(KEY_BALANCE, 500000);
            admin.put("avatar", "avatar_6");
            users.put("admin", admin);

            // User mẫu
            JSONObject user = new JSONObject();
            user.put("password", "123456");
            user.put("name", "user");
            user.put("email", "user@cinema.com");
            user.put("phone", "0900000002");
            user.put("role", ROLE_USER);
            user.put(KEY_BALANCE, 500000);
            user.put("avatar", "avatar_1");
            users.put("user", user);

            prefs.edit()
                    .putString(KEY_USERS, users.toString())
                    .putBoolean(KEY_SEEDED, true)
                    .apply();
        } catch (JSONException ignored) {
        }
    }

    // ─── Trạng thái đăng nhập ────────────────────────────────────────────────
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(prefs.getString(KEY_ROLE, ROLE_USER));
    }

    // ─── Lưu / xoá session ───────────────────────────────────────────────────
    public void saveSession(String username, String email, String name, String phone, String role, String avatarName) {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_USERNAME, username)
                .putString(KEY_EMAIL, email)
                .putString(KEY_NAME, name)
                .putString(KEY_PHONE, phone)
                .putString(KEY_ROLE, role)
                .putString(KEY_AVATAR, avatarName)
                .apply();
    }

    public void logout() {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, false)
                .remove(KEY_USERNAME)
                .remove(KEY_EMAIL)
                .remove(KEY_NAME)
                .remove(KEY_PHONE)
                .remove(KEY_ROLE)
                .remove(KEY_AVATAR)
                .apply();
    }

    // ─── Getters ─────────────────────────────────────────────────────────────
    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "");
    }

    public String getPhone() {
        return prefs.getString(KEY_PHONE, "");
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, ROLE_USER);
    }

    // ─── Đăng ký ─────────────────────────────────────────────────────────────
    public int registerUser(String username, String email, String password, String name, String phone) {
        try {
            JSONObject users = getUsersJson();
            String key = username.toLowerCase().trim();
            if (users.has(key)) {
                return -1; // username đã tồn tại
            }
            // Kiểm tra email trùng
            String targetEmail = email.toLowerCase().trim();
            Iterator<String> keys = users.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                JSONObject u = users.getJSONObject(k);
                if (targetEmail.equals(u.optString("email", "").toLowerCase().trim())) {
                    return -2; // email đã tồn tại
                }
            }
            JSONObject user = new JSONObject();
            user.put("password", password);
            user.put("name", name);
            user.put("email", targetEmail);
            user.put("phone", phone);
            user.put("role", ROLE_USER);
            user.put(KEY_BALANCE, 500000);
            user.put("avatar", "avatar_1");
            users.put(key, user);
            prefs.edit().putString(KEY_USERS, users.toString()).apply();
            return 1; // Đăng ký thành công
        } catch (JSONException e) {
            return 0;
        }
    }

    // ─── Đăng nhập bằng username ─────────────────────────────────────────────
    public boolean loginUser(String username, String password) {
        try {
            JSONObject users = getUsersJson();
            String key = username.toLowerCase().trim();
            if (!users.has(key)) {
                return false;
            }
            JSONObject user = users.getJSONObject(key);
            if (!user.getString("password").equals(password)) {
                return false;
            }
            saveSession(
                    key,
                    user.optString("email", ""),
                    user.getString("name"),
                    user.optString("phone", ""),
                    user.optString("role", ROLE_USER),
                    user.optString("avatar", "avatar_1")
            );
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    // ─── Cập nhật hồ sơ ──────────────────────────────────────────────────────
    public boolean updateProfile(String name, String phone, String newPassword) {
        return updateProfile(name, phone, newPassword, getMyAvatarName());
    }

    public boolean updateProfile(String name, String phone, String newPassword, String avatarName) {
        try {
            String username = getUsername();
            JSONObject users = getUsersJson();
            if (!users.has(username)) return false;
            JSONObject user = users.getJSONObject(username);
            user.put("name", name);
            user.put("phone", phone);
            user.put("avatar", avatarName);
            if (newPassword != null && !newPassword.isEmpty()) {
                user.put("password", newPassword);
            }
            users.put(username, user);
            prefs.edit().putString(KEY_USERS, users.toString()).apply();
            // Cập nhật session
            saveSession(username, user.optString("email", ""), name, phone, user.optString("role", ROLE_USER), avatarName);
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    // ─── Admin: lấy danh sách người dùng ─────────────────────────────────────
    public List<UserData> getAllUsers() {
        List<UserData> list = new ArrayList<>();
        try {
            JSONObject users = getUsersJson();
            Iterator<String> keys = users.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject u = users.getJSONObject(key);
                list.add(new UserData(
                        key,
                        u.optString("name", ""),
                        u.optString("email", ""),
                        u.optString("phone", ""),
                        u.optString("role", ROLE_USER)
                ));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    // ─── Admin: xóa người dùng ───────────────────────────────────────────────
    public boolean deleteUser(String username) {
        if (username.equals(getUsername())) return false; // không xóa chính mình
        try {
            JSONObject users = getUsersJson();
            if (!users.has(username)) return false;
            users.remove(username);
            prefs.edit().putString(KEY_USERS, users.toString()).apply();
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    // ─── Admin: đếm tổng người dùng ──────────────────────────────────────────
    public int getTotalUsers() {
        return getAllUsers().size();
    }

    // ─── Admin: đếm tổng vé ──────────────────────────────────────────────────
    public int getTotalTickets() {
        int total = 0;
        List<UserData> allUsers = getAllUsers();
        for (UserData user : allUsers) {
            String raw = prefs.getString(KEY_TICKETS + "_" + user.username, "[]");
            try {
                JSONArray arr = new JSONArray(raw);
                total += arr.length();
            } catch (JSONException ignored) {
            }
        }
        return total;
    }

    // ─── Yêu thích ───────────────────────────────────────────────────────────
    private JSONObject getUsersJson() throws JSONException {
        String raw = prefs.getString(KEY_USERS, "{}");
        return new JSONObject(raw);
    }

    public Set<Integer> getFavoriteIds() {
        Set<Integer> ids = new HashSet<>();
        String raw = prefs.getString(KEY_FAVORITES + "_" + getUsername(), "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                ids.add(arr.getInt(i));
            }
        } catch (JSONException ignored) {
        }
        return ids;
    }

    public void toggleFavorite(int movieId) {
        Set<Integer> ids = new HashSet<>(getFavoriteIds());
        if (ids.contains(movieId)) {
            ids.remove(movieId);
        } else {
            ids.add(movieId);
        }
        saveFavoriteIds(ids);
    }

    public boolean isFavorite(int movieId) {
        return getFavoriteIds().contains(movieId);
    }

    private void saveFavoriteIds(Set<Integer> ids) {
        JSONArray arr = new JSONArray();
        for (int id : ids) {
            arr.put(id);
        }
        prefs.edit().putString(KEY_FAVORITES + "_" + getUsername(), arr.toString()).apply();
    }

    // ─── Vé ──────────────────────────────────────────────────────────────────
    public void addTicket(String movieTitle, String cinema, String showtime, String seats) {
        List<TicketData> tickets = getTickets();
        tickets.add(0, new TicketData(movieTitle, cinema, showtime, seats));
        saveTickets(tickets);
    }

    public List<com.example.cinama_booking.model.Ticket> getTicketList() {
        List<com.example.cinama_booking.model.Ticket> result = new ArrayList<>();
        for (TicketData t : getTickets()) {
            result.add(new com.example.cinama_booking.model.Ticket(
                    t.movieTitle, t.cinema, t.showtime, t.seats));
        }
        return result;
    }

    private List<TicketData> getTickets() {
        List<TicketData> list = new ArrayList<>();
        String raw = prefs.getString(KEY_TICKETS + "_" + getUsername(), "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new TicketData(
                        o.getString("movieTitle"),
                        o.getString("cinema"),
                        o.getString("showtime"),
                        o.getString("seats")));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    private void saveTickets(List<TicketData> tickets) {
        JSONArray arr = new JSONArray();
        for (TicketData t : tickets) {
            JSONObject o = new JSONObject();
            try {
                o.put("movieTitle", t.movieTitle);
                o.put("cinema", t.cinema);
                o.put("showtime", t.showtime);
                o.put("seats", t.seats);
                arr.put(o);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_TICKETS + "_" + getUsername(), arr.toString()).apply();
    }

    // ─── Ghế đã bán ──────────────────────────────────────────────────────────
    public java.util.Set<String> getOccupiedSeats(int movieId, String showtime) {
        java.util.Set<String> occupied = new java.util.HashSet<>();
        String key = "occupied_seats_" + movieId + "_" + showtime;
        String raw = prefs.getString(key, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                occupied.add(arr.getString(i));
            }
        } catch (JSONException ignored) {
        }
        return occupied;
    }

    public void addOccupiedSeats(int movieId, String showtime, String seatsCsv) {
        java.util.Set<String> occupied = getOccupiedSeats(movieId, showtime);
        String[] parts = seatsCsv.split("\\s*,\\s*");
        for (String part : parts) {
            if (!part.isEmpty()) {
                occupied.add(part);
            }
        }
        String key = "occupied_seats_" + movieId + "_" + showtime;
        JSONArray arr = new JSONArray();
        for (String s : occupied) {
            arr.put(s);
        }
        prefs.edit().putString(key, arr.toString()).apply();
    }

    // ─── Số dư tài khoản giả lập ──────────────────────────────────────────────
    public int getMyBalance() {
        try {
            JSONObject users = getUsersJson();
            String username = getUsername();
            if (users.has(username)) {
                JSONObject user = users.getJSONObject(username);
                return user.optInt(KEY_BALANCE, 500000);
            }
        } catch (JSONException ignored) {
        }
        return 500000;
    }

    public boolean deductBalance(int amount) {
        try {
            JSONObject users = getUsersJson();
            String username = getUsername();
            if (!users.has(username)) {
                return false;
            }
            JSONObject user = users.getJSONObject(username);
            int currentBalance = user.optInt(KEY_BALANCE, 500000);
            if (currentBalance < amount) {
                return false;
            }
            user.put(KEY_BALANCE, currentBalance - amount);
            users.put(username, user);
            prefs.edit().putString(KEY_USERS, users.toString()).apply();
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    // ─── Ảnh đại diện giả lập ──────────────────────────────────────────────────
    public String getMyAvatarName() {
        return prefs.getString(KEY_AVATAR, "avatar_1");
    }

    public int getMyAvatarResId() {
        return getAvatarResId(getMyAvatarName());
    }

    public int getAvatarResId(String avatarName) {
        if (avatarName == null || avatarName.isEmpty() || "ic_profile".equals(avatarName)) {
            return com.example.cinama_booking.R.drawable.ic_profile;
        }
        int resId = context.getResources().getIdentifier(avatarName, "drawable", context.getPackageName());
        return resId != 0 ? resId : com.example.cinama_booking.R.drawable.ic_profile;
    }

    // ─── Inner classes ────────────────────────────────────────────────────────
    private static class TicketData {
        final String movieTitle;
        final String cinema;
        final String showtime;
        final String seats;

        TicketData(String movieTitle, String cinema, String showtime, String seats) {
            this.movieTitle = movieTitle;
            this.cinema = cinema;
            this.showtime = showtime;
            this.seats = seats;
        }
    }

    public static class UserData {
        public final String username;
        public final String name;
        public final String email;
        public final String phone;
        public final String role;

        public UserData(String username, String name, String email, String phone, String role) {
            this.username = username;
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.role = role;
        }
    }
    public boolean isPhoneExists(String phone) {
        try {
            JSONObject users = getUsersJson();
            Iterator<String> keys = users.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject user = users.getJSONObject(key);
                String storedPhone = user.optString("phone", "").trim();
                if (storedPhone.equals(phone.trim())) {
                    return true; // Số điện thoại đã tồn tại
                }
            }
        } catch (JSONException e) {
            return false;
        }
        return false; // Không trùng
    }}
