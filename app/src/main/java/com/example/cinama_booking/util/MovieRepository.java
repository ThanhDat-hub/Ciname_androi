package com.example.cinama_booking.util;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.cinama_booking.model.Movie;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class MovieRepository {
    private static final String MOVIE_PREF_NAME = "cinema_movies_prefs";
    private static final String KEY_MOVIES_JSON = "movies_list";
    private static SharedPreferences moviePrefs;
    private static final List<Movie> ALL_MOVIES = new ArrayList<>();
    private static int nextId = 100;
    private static boolean initialized = false;

    static {
        seedDefaultMovies();
    }

    private MovieRepository() {
    }

    public static void init(Context context) {
        if (initialized) return;
        moviePrefs = context.getApplicationContext().getSharedPreferences(MOVIE_PREF_NAME, Context.MODE_PRIVATE);
        loadMoviesFromPrefs();
        initialized = true;
    }

    private static void seedDefaultMovies() {
        ALL_MOVIES.clear();
        ALL_MOVIES.add(new Movie(1, "Avengers: Hồi Kết", "Hành động - Viễn tưởng", "action",
                8.4f, 181, "", false,
                new String[]{"09:00", "12:30", "16:00", "19:30", "22:00"}));
        ALL_MOVIES.add(new Movie(2, "Spider-Man: No Way Home", "Hành động - Phiêu lưu", "action",
                8.2f, 148, "", false,
                new String[]{"10:00", "13:30", "17:00", "20:30"}));
        ALL_MOVIES.add(new Movie(3, "The Dark Knight", "Hành động - Tội phạm", "action",
                9.0f, 152, "", false,
                new String[]{"11:00", "14:30", "18:00", "21:15"}));
        ALL_MOVIES.add(new Movie(4, "Inception", "Khoa học viễn tưởng", "scifi",
                8.8f, 148, "", false,
                new String[]{"10:30", "14:00", "17:30", "21:00"}));
        ALL_MOVIES.add(new Movie(5, "Interstellar", "Khoa học viễn tưởng", "scifi",
                8.7f, 169, "", false,
                new String[]{"09:30", "13:00", "16:30", "20:00"}));
        ALL_MOVIES.add(new Movie(7, "Avatar", "Khoa học viễn tưởng", "scifi",
                8.1f, 162, "", false,
                new String[]{"10:00", "14:00", "18:30"}));
        ALL_MOVIES.add(new Movie(11, "Deadpool & Wolverine", "Hành động - Hài", "action",
                8.2f, 128, "", false,
                new String[]{"10:30", "14:00", "19:00"}));
        ALL_MOVIES.add(new Movie(8, "Avatar: The Way of Water", "Khoa học viễn tưởng", "scifi",
                0f, 0, "", true,
                new String[]{}));
        ALL_MOVIES.add(new Movie(12, "Avengers: Doomsday", "Hành động - Viễn tưởng", "action",
                0f, 0, "", true,
                new String[]{}));
    }

    private static void loadMoviesFromPrefs() {
        if (moviePrefs == null) return;
        String json = moviePrefs.getString(KEY_MOVIES_JSON, null);
        if (json == null) {
            seedDefaultMovies();
            saveMoviesToPrefs();
        } else {
            try {
                ALL_MOVIES.clear();
                JSONArray arr = new JSONArray(json);
                int maxId = 100;
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    int id = obj.getInt("id");
                    String title = obj.getString("title");
                    String genre = obj.getString("genre");
                    String category = obj.getString("category");
                    double rating = obj.getDouble("rating");
                    int duration = obj.getInt("duration");
                    String posterUrl = obj.optString("posterUrl", "");
                    boolean comingSoon = obj.getBoolean("comingSoon");

                    JSONArray stArr = obj.getJSONArray("showtimes");
                    String[] showtimes = new String[stArr.length()];
                    for (int j = 0; j < stArr.length(); j++) {
                        showtimes[j] = stArr.getString(j);
                    }
                    ALL_MOVIES.add(new Movie(id, title, genre, category, (float) rating, duration, posterUrl, comingSoon, showtimes));
                    if (id >= maxId) {
                        maxId = id + 1;
                    }
                }
                nextId = maxId;
            } catch (JSONException e) {
                seedDefaultMovies();
            }
        }
    }

    private static void saveMoviesToPrefs() {
        if (moviePrefs == null) return;
        JSONArray arr = new JSONArray();
        for (Movie m : ALL_MOVIES) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("id", m.getId());
                obj.put("title", m.getTitle());
                obj.put("genre", m.getGenre());
                obj.put("category", m.getCategory());
                obj.put("rating", m.getRating());
                obj.put("duration", m.getDurationMinutes());
                obj.put("posterUrl", m.getPosterUrl());
                obj.put("comingSoon", m.isComingSoon());

                JSONArray stArr = new JSONArray();
                for (String st : m.getShowtimes()) {
                    stArr.put(st);
                }
                obj.put("showtimes", stArr);
                arr.put(obj);
            } catch (JSONException ignored) {
            }
        }
        moviePrefs.edit().putString(KEY_MOVIES_JSON, arr.toString()).apply();
    }

    public static List<Movie> getAllMovies() {
        return new ArrayList<>(ALL_MOVIES);
    }

    public static List<Movie> getHotMovies() {
        List<Movie> hot = new ArrayList<>();
        for (Movie m : ALL_MOVIES) {
            if (!m.isComingSoon() && m.getRating() >= 8.0f) {
                hot.add(m);
            }
        }
        return hot;
    }

    public static List<Movie> getNowShowing() {
        List<Movie> list = new ArrayList<>();
        for (Movie m : ALL_MOVIES) {
            if (!m.isComingSoon()) {
                list.add(m);
            }
        }
        return list;
    }

    public static List<Movie> getComingSoon() {
        List<Movie> list = new ArrayList<>();
        for (Movie m : ALL_MOVIES) {
            if (m.isComingSoon()) {
                list.add(m);
            }
        }
        return list;
    }

    public static List<Movie> getBannerMovies() {
        List<Movie> banners = new ArrayList<>();
        for (Movie m : ALL_MOVIES) {
            if (!m.isComingSoon() && banners.size() < 4) {
                banners.add(m);
            }
        }
        return banners;
    }

    public static List<Movie> filterByCategory(String category) {
        if ("all".equals(category)) {
            return getNowShowing();
        }
        List<Movie> list = new ArrayList<>();
        for (Movie m : ALL_MOVIES) {
            if (!m.isComingSoon() && m.getCategory().equals(category)) {
                list.add(m);
            }
        }
        return list;
    }

    public static List<Movie> search(String query) {
        String q = query.toLowerCase().trim();
        List<Movie> list = new ArrayList<>();
        for (Movie m : ALL_MOVIES) {
            if (m.getTitle().toLowerCase().contains(q)
                    || m.getGenre().toLowerCase().contains(q)) {
                list.add(m);
            }
        }
        return list;
    }

    public static Movie getById(int id) {
        for (Movie m : ALL_MOVIES) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }

    public static List<Movie> getFavorites(java.util.Collection<Integer> ids) {
        List<Movie> list = new ArrayList<>();
        for (Movie m : ALL_MOVIES) {
            if (ids.contains(m.getId())) {
                list.add(m);
            }
        }
        return list;
    }

    // ─── Admin operations ────────────────────────────────────────────────────

    /** Thêm phim mới (Admin) */
    public static Movie addMovie(String title, String genre, String category,
                                  float rating, int duration, boolean comingSoon,
                                  String[] showtimes) {
        Movie movie = new Movie(nextId++, title, genre, category,
                rating, duration, "", comingSoon, showtimes);
        ALL_MOVIES.add(movie);
        saveMoviesToPrefs();
        return movie;
    }

    /** Xóa phim theo id (Admin) - trả về true nếu xóa thành công */
    public static boolean removeMovie(int id) {
        boolean removed = ALL_MOVIES.removeIf(m -> m.getId() == id);
        if (removed) {
            saveMoviesToPrefs();
        }
        return removed;
    }

    public static int getNowShowingCount() {
        return getNowShowing().size();
    }

    public static int getComingSoonCount() {
        return getComingSoon().size();
    }
}
