package com.example.cinama_booking.util;

import android.widget.ImageView;

import com.example.cinama_booking.R;
import com.example.cinama_booking.model.Movie;

public final class PosterLoader {

    private PosterLoader() {
    }

    /** Hiển thị poster ảnh thật đóng gói trong app. */
    public static void load(ImageView imageView, Movie movie) {
        int posterRes = posterResFor(movie.getId());
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setImageResource(posterRes);
    }

    public static int posterResFor(int movieId) {
        switch (movieId) {
            case 1:
                return R.drawable.poster_01;
            case 2:
                return R.drawable.poster_02;
            case 3:
                return R.drawable.poster_03;
            case 4:
                return R.drawable.poster_04;
            case 5:
                return R.drawable.poster_05;
            case 7:
                return R.drawable.poster_07;
            case 8:
                return R.drawable.poster_08;
            case 11:
                return R.drawable.poster_11;
            case 12:
                return R.drawable.poster_12;
            default:
                return R.drawable.bg_poster_placeholder;
        }
    }
}
