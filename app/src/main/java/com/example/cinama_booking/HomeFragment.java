package com.example.cinama_booking;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.cinama_booking.adapter.BannerAdapter;
import com.example.cinama_booking.adapter.MovieHorizontalAdapter;
import com.example.cinama_booking.adapter.MovieVerticalAdapter;
import com.example.cinama_booking.model.Movie;
import com.example.cinama_booking.util.BookingDialogHelper;
import com.example.cinama_booking.util.MovieRepository;
import com.example.cinama_booking.util.SessionManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment {

    private SessionManager sessionManager;
    private BannerAdapter bannerAdapter;
    private MovieHorizontalAdapter hotAdapter  ;
    private MovieVerticalAdapter nowShowingAdapter;
    private MovieVerticalAdapter comingSoonAdapter;

    private final Handler bannerHandler = new Handler(Looper.getMainLooper());
    private Runnable bannerRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = ((HomeActivity) requireActivity()).getSessionManager();

        TextView tvUserName = view.findViewById(R.id.tvUserName);
        tvUserName.setText(sessionManager.getName());

        ImageButton btnNotifications = view.findViewById(R.id.btnNotifications);
        btnNotifications.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Không có thông báo mới", Toast.LENGTH_SHORT).show());

        setupSearch(view);
        setupBanner(view);
        setupCategories(view);
        setupRecyclerViews(view);
        loadAllData();
    }

    private void setupSearch(View view) {
        EditText etSearch = view.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    loadAllData();
                } else {
                    List<Movie> results = MovieRepository.search(query);
                    java.util.List<Movie> nowShowing = new java.util.ArrayList<>();
                    java.util.List<Movie> hot = new java.util.ArrayList<>();
                    java.util.List<Movie> comingSoon = new java.util.ArrayList<>();

                    for (Movie m : results) {
                        if (m.isComingSoon()) {
                            comingSoon.add(m);
                        } else {
                            nowShowing.add(m);
                            if (m.getRating() >= 8.0f) {
                                hot.add(m);
                            }
                        }
                    }

                    nowShowingAdapter.setMovies(nowShowing);
                    hotAdapter.setMovies(hot);
                    comingSoonAdapter.setMovies(comingSoon);
                }
            }
        });
    }

    private void setupBanner(View view) {
        ViewPager2 bannerPager = view.findViewById(R.id.bannerPager);
        TabLayout indicator = view.findViewById(R.id.bannerIndicator);

        bannerAdapter = new BannerAdapter();
        bannerAdapter.setOnBannerActionListener(movie -> showBooking(movie));
        bannerPager.setAdapter(bannerAdapter);

        new TabLayoutMediator(indicator, bannerPager, (tab, position) -> {
        }).attach();

        bannerRunnable = new Runnable() {
            @Override
            public void run() {
                if (bannerAdapter.getItemCount() > 0) {
                    int next = (bannerPager.getCurrentItem() + 1) % bannerAdapter.getItemCount();
                    bannerPager.setCurrentItem(next, true);
                }
                bannerHandler.postDelayed(this, 4000);
            }
        };
    }

    private void setupCategories(View view) {
        ChipGroup chipGroup = view.findViewById(R.id.chipGroupCategory);
        String[][] categories = {
                {"all", getString(R.string.cat_all)},
                {"action", getString(R.string.cat_action)},
                {"comedy", getString(R.string.cat_comedy)},
                {"drama", getString(R.string.cat_drama)},
                {"scifi", getString(R.string.cat_scifi)},
                {"horror", getString(R.string.cat_horror)}
        };

        for (String[] cat : categories) {
            Chip chip = new Chip(requireContext());
            chip.setText(cat[1]);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_unselected);
            chip.setTextColor(getResources().getColor(R.color.text_primary, null));
            chip.setTag(cat[0]);
            chipGroup.addView(chip);
        }

        if (chipGroup.getChildCount() > 0) {
            ((Chip) chipGroup.getChildAt(0)).setChecked(true);
        }

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            Chip selected = group.findViewById(checkedIds.get(0));
            if (selected != null && selected.getTag() != null) {
                nowShowingAdapter.setMovies(MovieRepository.filterByCategory((String) selected.getTag()));
            }
        });
    }

    private void setupRecyclerViews(View view) {
        RecyclerView rvHot = view.findViewById(R.id.rvHotMovies);
        RecyclerView rvNow = view.findViewById(R.id.rvNowShowing);
        RecyclerView rvSoon = view.findViewById(R.id.rvComingSoon);

        hotAdapter = new MovieHorizontalAdapter();
        nowShowingAdapter = new MovieVerticalAdapter();
        comingSoonAdapter = new MovieVerticalAdapter();

        MovieHorizontalAdapter.FavoriteChecker checker =
                movieId -> sessionManager.isFavorite(movieId);

        hotAdapter.setFavoriteChecker(checker);
        nowShowingAdapter.setFavoriteChecker(checker);

        hotAdapter.setListener(new MovieHorizontalAdapter.MovieActionListener() {
            @Override
            public void onFavoriteClick(Movie movie) {
                toggleFavorite(movie);
            }

            @Override
            public void onItemClick(Movie movie) {
                showBooking(movie);
            }
        });

        MovieVerticalAdapter.MovieActionListener verticalListener =
                new MovieVerticalAdapter.MovieActionListener() {
                    @Override
                    public void onBookClick(Movie movie) {
                        showBooking(movie);
                    }

                    @Override
                    public void onFavoriteClick(Movie movie) {
                        toggleFavorite(movie);
                    }
                };
        nowShowingAdapter.setListener(verticalListener);
        comingSoonAdapter.setListener(verticalListener);

        rvHot.setLayoutManager(new LinearLayoutManager(requireContext(),
                LinearLayoutManager.HORIZONTAL, false));
        rvHot.setAdapter(hotAdapter);

        rvNow.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvNow.setAdapter(nowShowingAdapter);

        rvSoon.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvSoon.setAdapter(comingSoonAdapter);
    }

    private void loadAllData() {
        bannerAdapter.setMovies(MovieRepository.getBannerMovies());
        hotAdapter.setMovies(MovieRepository.getHotMovies());
        nowShowingAdapter.setMovies(MovieRepository.getNowShowing());
        comingSoonAdapter.setMovies(MovieRepository.getComingSoon());
        refreshFavorites();
    }

    private void toggleFavorite(Movie movie) {
        boolean wasFavorite = sessionManager.isFavorite(movie.getId());
        sessionManager.toggleFavorite(movie.getId());
        refreshFavorites();
        int msg = wasFavorite ? R.string.removed_favorite : R.string.added_favorite;
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
    }

    private void refreshFavorites() {
        hotAdapter.notifyDataSetChanged();
        nowShowingAdapter.notifyDataSetChanged();
    }

    private void showBooking(Movie movie) {
        BookingDialogHelper.show(requireContext(), movie, sessionManager, null);
    }

    @Override
    public void onResume() {
        super.onResume();
        bannerHandler.postDelayed(bannerRunnable, 4000);
    }

    @Override
    public void onPause() {
        super.onPause();
        bannerHandler.removeCallbacks(bannerRunnable);
    }
}
