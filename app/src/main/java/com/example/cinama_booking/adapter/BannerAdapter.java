package com.example.cinama_booking.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerViewHolder> {

    public interface OnBannerActionListener {
        void onBookClick(Movie movie);
    }

    private final List<Movie> movies = new ArrayList<>();
    private OnBannerActionListener listener;

    public void setMovies(List<Movie> data) {
        movies.clear();
        movies.addAll(data);
        notifyDataSetChanged();
    }

    public void setOnBannerActionListener(OnBannerActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public BannerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_banner, parent, false);
        return new BannerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerViewHolder holder, int position) {
        Movie movie = movies.get(position);
        holder.tvTitle.setText(movie.getTitle());
        holder.tvRating.setText(String.format(Locale.getDefault(), "%.1f", movie.getRating()));
        holder.tvGenre.setText(movie.getGenre());
        loadPoster(holder.imgBanner, movie);
        holder.tvPosterLabel.setVisibility(View.GONE);
        holder.btnBook.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBookClick(movie);
            }
        });
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    public static void loadPoster(ImageView imageView, Movie movie) {
        PosterLoader.load(imageView, movie);
    }

    static class BannerViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgBanner;
        final TextView tvPosterLabel;
        final TextView tvTitle;
        final TextView tvRating;
        final TextView tvGenre;
        final MaterialButton btnBook;

        BannerViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBanner = itemView.findViewById(R.id.imgBanner);
            tvPosterLabel = itemView.findViewById(R.id.tvBannerPosterLabel);
            tvTitle = itemView.findViewById(R.id.tvBannerTitle);
            tvRating = itemView.findViewById(R.id.tvBannerRating);
            tvGenre = itemView.findViewById(R.id.tvBannerGenre);
            btnBook = itemView.findViewById(R.id.btnBannerBook);
        }
    }
}
