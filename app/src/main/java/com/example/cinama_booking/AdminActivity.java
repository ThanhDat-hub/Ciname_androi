package com.example.cinama_booking;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.cinama_booking.util.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class    AdminActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn() || !sessionManager.isAdmin()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.admin_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        BottomNavigationView bottomNav = findViewById(R.id.admin_bottom_nav);
        if (savedInstanceState == null) {
            loadFragment(new AdminHomeFragment());
            bottomNav.setSelectedItemId(R.id.admin_nav_dashboard);
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment;
            int id = item.getItemId();
            if (id == R.id.admin_nav_dashboard) {
                fragment = new AdminHomeFragment();
            } else if (id == R.id.admin_nav_movies) {
                fragment = new AdminMoviesFragment();
            } else if (id == R.id.admin_nav_users) {
                fragment = new AdminUsersFragment();
            } else {
                return false;
            }
            loadFragment(fragment);
            return true;
        });
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public void navigateTo(int navId) {
        BottomNavigationView nav = findViewById(R.id.admin_bottom_nav);
        nav.setSelectedItemId(navId);
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.admin_fragment_container, fragment)
                .commit();
    }
}
