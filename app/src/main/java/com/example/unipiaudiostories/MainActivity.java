package com.example.unipiaudiostories;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.unipiaudiostories.fragments.HomeFragment;
import com.example.unipiaudiostories.fragments.SettingsFragment;
import com.example.unipiaudiostories.fragments.StatsFragment;
import com.example.unipiaudiostories.helpers.LocaleHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_DARK_MODE_SET = "dark_mode_set";

    private BottomNavigationView bottomNav;
    private TextView tvSubtitle;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.applySavedLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applyDarkMode();
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupBottomNavigation();

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
            updateHeader(R.id.nav_home);
        }
    }

    private void applyDarkMode() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean userHasSetPreference = prefs.getBoolean(KEY_DARK_MODE_SET, false);
        
        if (userHasSetPreference) {
            boolean isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false);
            AppCompatDelegate.setDefaultNightMode(
                isDarkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    private void initViews() {
        bottomNav = findViewById(R.id.bottomNav);
        tvSubtitle = findViewById(R.id.tvSubtitle);
    }

    private void setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Fragment selectedFragment = null;

            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_stats) {
                selectedFragment = new StatsFragment();
            } else if (itemId == R.id.nav_settings) {
                selectedFragment = new SettingsFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                updateHeader(itemId);
                return true;
            }

            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    private void updateHeader(int itemId) {
        if (itemId == R.id.nav_home) {
            tvSubtitle.setText(R.string.discover_stories);
        } else if (itemId == R.id.nav_stats) {
            tvSubtitle.setText(R.string.your_statistics);
        } else if (itemId == R.id.nav_settings) {
            tvSubtitle.setText(R.string.customize_app);
        }
    }
}