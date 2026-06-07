package com.example.cinama_booking.model;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

public class Movie implements Serializable {
    private final int id;
    private final String title;
    private final String genre;
    private final String category;
    private final float rating;
    private final int durationMinutes;
    private final String posterUrl;
    private final boolean comingSoon;
    private final String[] showtimes;

    public Movie(int id, String title, String genre, String category, float rating,
                 int durationMinutes, String posterUrl, boolean comingSoon, String[] showtimes) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.category = category;
        this.rating = rating;
        this.durationMinutes = durationMinutes;
        this.posterUrl = posterUrl;
        this.comingSoon = comingSoon;
        this.showtimes = showtimes;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public String getCategory() {
        return category;
    }

    public float getRating() {
        return rating;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public boolean isComingSoon() {
        return comingSoon;
    }

    public List<String> getShowtimes() {
        return Arrays.asList(showtimes);
    }
}
