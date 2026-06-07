package com.example.cinama_booking;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinama_booking.model.Movie;
import com.example.cinama_booking.util.MovieRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

public class AdminMoviesFragment extends Fragment {

    private AdminMovieAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_movies, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rv = view.findViewById(R.id.rvAdminMovies);
        adapter = new AdminMovieAdapter();
        adapter.setMovies(MovieRepository.getAllMovies());
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        adapter.setOnDeleteListener(movie ->
                new AlertDialog.Builder(requireContext(), R.style.Theme_Cinama_booking_Dialog)
                        .setTitle("Xóa phim")
                        .setMessage(getString(R.string.admin_delete_confirm) + "\n\"" + movie.getTitle() + "\"")
                        .setPositiveButton("Xóa", (d, w) -> {
                            MovieRepository.removeMovie(movie.getId());
                            adapter.setMovies(MovieRepository.getAllMovies());
                            Toast.makeText(requireContext(), R.string.admin_movie_deleted, Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(R.string.cancel, null)
                        .show());

        FloatingActionButton fab = view.findViewById(R.id.fabAddMovie);
        fab.setOnClickListener(v -> showAddMovieDialog());
    }

    private void showAddMovieDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_movie, null);

        TextInputEditText etTitle = dialogView.findViewById(R.id.etMovieTitle);
        TextInputEditText etGenre = dialogView.findViewById(R.id.etMovieGenre);
        TextInputEditText etCategory = dialogView.findViewById(R.id.etMovieCategory);
        TextInputEditText etDuration = dialogView.findViewById(R.id.etMovieDuration);
        TextInputEditText etRating = dialogView.findViewById(R.id.etMovieRating);
        TextInputEditText etShowtimes = dialogView.findViewById(R.id.etMovieShowtimes);
        CheckBox cbComingSoon = dialogView.findViewById(R.id.cbComingSoon);

        new AlertDialog.Builder(requireContext(), R.style.Theme_Cinama_booking_Dialog)
                .setTitle(R.string.admin_add_movie)
                .setView(dialogView)
                .setPositiveButton("Thêm", (d, w) -> {
                    String title = textOf(etTitle);
                    String genre = textOf(etGenre);
                    String category = textOf(etCategory);
                    String durStr = textOf(etDuration);
                    String ratingStr = textOf(etRating);
                    String showtimesStr = textOf(etShowtimes);
                    boolean comingSoon = cbComingSoon.isChecked();

                    if (title.isEmpty() || genre.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int duration = durStr.isEmpty() ? 0 : Integer.parseInt(durStr);
                    float rating = ratingStr.isEmpty() ? 0f : Float.parseFloat(ratingStr);
                    String[] showtimes = showtimesStr.isEmpty() ? new String[]{} :
                            showtimesStr.split("\\s*,\\s*");
                    String cat = category.isEmpty() ? "action" : category.toLowerCase().trim();

                    MovieRepository.addMovie(title, genre, cat, rating, duration, comingSoon, showtimes);
                    adapter.setMovies(MovieRepository.getAllMovies());
                    Toast.makeText(requireContext(), R.string.admin_movie_added, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private static String textOf(TextInputEditText e) {
        return e.getText() != null ? e.getText().toString().trim() : "";
    }
}
