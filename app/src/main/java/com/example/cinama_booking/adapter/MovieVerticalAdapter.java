package com.example.cinama_booking.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinama_booking.R;
import com.example.cinama_booking.model.Movie;
import com.example.cinama_booking.util.PosterLoader;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MovieVerticalAdapter extends RecyclerView.Adapter<MovieVerticalAdapter.ViewHolder> {

    public interface MovieActionListener {
        void onBookClick(Movie movie);

        void onFavoriteClick(Movie movie);
    }

    private final List<Movie> movies = new ArrayList<>();
    private MovieActionListener listener;
    private MovieHorizontalAdapter.FavoriteChecker favoriteChecker;

    public void setMovies(List<Movie> data) {
        movies.clear();
        movies.addAll(data);
        notifyDataSetChanged();
    }

    public void setListener(MovieActionListener listener) {
        this.listener = listener;
    }

    public void setFavoriteChecker(MovieHorizontalAdapter.FavoriteChecker checker) {
        this.favoriteChecker = checker;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movie_vertical, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Movie movie = movies.get(position);
        holder.tvTitle.setText(movie.getTitle());
        holder.tvGenre.setText(movie.getGenre());
        holder.tvRating.setText(String.format(Locale.getDefault(), "%.1f", movie.getRating()));
        holder.tvDuration.setText(holder.itemView.getContext().getString(
                R.string.duration_format, movie.getDurationMinutes()));
        PosterLoader.load(holder.imgPoster, movie);
        holder.tvPosterLabel.setVisibility(View.GONE);

        boolean fav = favoriteChecker != null && favoriteChecker.isFavorite(movie.getId());
        holder.btnFavorite.setImageResource(fav ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite);

        holder.btnBook.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBookClick(movie);
            }
        });
        holder.btnFavorite.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFavoriteClick(movie);
            }
        });
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgPoster;
        final TextView tvPosterLabel;
        final TextView tvTitle;
        final TextView tvGenre;
        final TextView tvRating;
        final TextView tvDuration;
        final MaterialButton btnBook;
        final ImageButton btnFavorite;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPoster = itemView.findViewById(R.id.imgPoster);
            tvPosterLabel = itemView.findViewById(R.id.tvPosterLabel);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            btnBook = itemView.findViewById(R.id.btnBook);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
        }
    }
}
