package com.example.unipiaudiostories;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.unipiaudiostories.fragments.HomeFragment;
import com.example.unipiaudiostories.fragments.SettingsFragment;
import com.example.unipiaudiostories.fragments.StatsFragment;
import com.example.unipiaudiostories.helpers.LocaleHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_DARK_MODE_SET = "dark_mode_set";

    private BottomNavigationView bottomNav;
    private TextView tvSubtitle;

    private ActivityResultLauncher<Intent> speechLauncher;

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
        setupVoiceCommand();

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

    private void setupVoiceCommand() {
        speechLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        ArrayList<String> results = result.getData()
                                .getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                        if (results != null && !results.isEmpty()) {
                            handleVoiceCommand(results.get(0).toLowerCase());
                        }
                    }
                }
        );

        ImageButton btnMic = findViewById(R.id.btnMic);
        btnMic.setOnClickListener(v -> startVoiceRecognition());
    }

    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        // χρηση της επιλεγμενης γλωσσας του app
        String lang = LocaleHelper.getSavedLanguage(this);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_prompt));

        try {
            speechLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, R.string.voice_not_supported, Toast.LENGTH_SHORT).show();
        }
    }

    private void handleVoiceCommand(String command) {
        // χρηση localized strings ωστε να δουλευει στην επιλεγμενη γλωσσα
        String home = getString(R.string.home).toLowerCase();
        String stats = getString(R.string.statistics).toLowerCase();
        String settings = getString(R.string.settings).toLowerCase();

        if (command.contains(stats)) {
            bottomNav.setSelectedItemId(R.id.nav_stats);
        } else if (command.contains(settings)) {
            bottomNav.setSelectedItemId(R.id.nav_settings);
        } else if (command.contains(home)) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        } else {
            Toast.makeText(this, R.string.voice_unknown, Toast.LENGTH_SHORT).show();
        }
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