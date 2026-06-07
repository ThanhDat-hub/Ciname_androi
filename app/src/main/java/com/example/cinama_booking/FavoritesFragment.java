package com.example.cinama_booking;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinama_booking.adapter.MovieHorizontalAdapter;
import com.example.cinama_booking.model.Movie;
import com.example.cinama_booking.util.BookingDialogHelper;
import com.example.cinama_booking.util.MovieRepository;
import com.example.cinama_booking.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class FavoritesFragment extends Fragment {

    private SessionManager sessionManager;
    private MovieHorizontalAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = ((HomeActivity) requireActivity()).getSessionManager();

        RecyclerView rv = view.findViewById(R.id.rvFavorites);
        TextView tvEmpty = view.findViewById(R.id.tvEmpty);

        adapter = new MovieHorizontalAdapter();
        adapter.setFavoriteChecker(sessionManager::isFavorite);
        adapter.setListener(new MovieHorizontalAdapter.MovieActionListener() {
            @Override
            public void onFavoriteClick(Movie movie) {
                sessionManager.toggleFavorite(movie.getId());
                loadFavorites(tvEmpty, rv);
                Toast.makeText(requireContext(), R.string.removed_favorite, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onItemClick(Movie movie) {
                BookingDialogHelper.show(requireContext(), movie, sessionManager, null);
            }
        });

        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rv.setAdapter(adapter);
        loadFavorites(tvEmpty, rv);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) {
            loadFavorites(getView().findViewById(R.id.tvEmpty), getView().findViewById(R.id.rvFavorites));
        }
    }

    private void loadFavorites(TextView tvEmpty, RecyclerView rv) {
        List<Integer> ids = new ArrayList<>(sessionManager.getFavoriteIds());
        List<Movie> favorites = MovieRepository.getFavorites(ids);
        adapter.setMovies(favorites);
        boolean empty = favorites.isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rv.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
