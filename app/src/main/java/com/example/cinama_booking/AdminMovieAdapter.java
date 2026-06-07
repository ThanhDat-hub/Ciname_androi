package com.example.cinama_booking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinama_booking.model.Movie;

import java.util.ArrayList;
import java.util.List;

public class AdminMovieAdapter extends RecyclerView.Adapter<AdminMovieAdapter.VH> {

    public interface OnDeleteListener {
        void onDelete(Movie movie);
    }

    private final List<Movie> movies = new ArrayList<>();
    private OnDeleteListener listener;

    public void setMovies(List<Movie> list) {
        movies.clear();
        movies.addAll(list);
        notifyDataSetChanged();
    }

    public void setOnDeleteListener(OnDeleteListener l) {
        this.listener = l;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_movie, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Movie m = movies.get(pos);
        h.tvTitle.setText(m.getTitle());
        h.tvGenre.setText(m.getGenre());
        h.tvStatus.setText(m.isComingSoon() ? "Sắp chiếu" : "Đang chiếu");
        if (m.isComingSoon()) {
            h.tvRating.setText("—");
        } else {
            h.tvRating.setText(String.format("⭐ %.1f · %d phút", m.getRating(), m.getDurationMinutes()));
        }
        h.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(m);
        });
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvGenre, tvStatus, tvRating;
        ImageView btnDelete;

        VH(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvAdminMovieTitle);
            tvGenre = v.findViewById(R.id.tvAdminMovieGenre);
            tvStatus = v.findViewById(R.id.tvAdminMovieStatus);
            tvRating = v.findViewById(R.id.tvAdminMovieRating);
            btnDelete = v.findViewById(R.id.btnDeleteMovie);
        }
    }
}
