package com.example.unipiaudiostories.fragments;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.unipiaudiostories.R;
import com.example.unipiaudiostories.helpers.LocaleHelper;
import com.google.android.material.switchmaterial.SwitchMaterial;

import static android.content.Context.MODE_PRIVATE;

public class SettingsFragment extends Fragment {

    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_DARK_MODE_SET = "dark_mode_set";

    private Spinner spinnerLanguage;
    private SwitchMaterial switchDarkMode;

    private String[] languageCodes = {"en", "el", "es"};
    private SharedPreferences prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = requireContext().getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        initViews(view);
        setupLanguageSpinner();
        setupDarkModeSwitch();
    }

    private void initViews(View view) {
        spinnerLanguage = view.findViewById(R.id.spinnerLanguage);
        switchDarkMode = view.findViewById(R.id.switchDarkMode);
    }

    private void setupLanguageSpinner() {
        String[] languages = {
                getString(R.string.lang_english),
                getString(R.string.lang_greek),
                getString(R.string.lang_spanish)
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.spinner_item,
                languages
        );
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerLanguage.setAdapter(adapter);

        String currentLang = LocaleHelper.getSavedLanguage(requireContext());
        for (int i = 0; i < languageCodes.length; i++) {
            if (languageCodes[i].equals(currentLang)) {
                spinnerLanguage.setSelection(i);
                break;
            }
        }

        spinnerLanguage.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            private boolean firstSelection = true;

            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                if (firstSelection) {
                    firstSelection = false;
                    return;
                }

                String selectedLang = languageCodes[position];
                String currentLang = LocaleHelper.getSavedLanguage(requireContext());

                if (!selectedLang.equals(currentLang)) {
                    LocaleHelper.setLocale(requireContext(), selectedLang);
                    requireActivity().recreate();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }

    private void setupDarkModeSwitch() {
        // Check if user has ever set a preference
        boolean userHasSetPreference = prefs.getBoolean(KEY_DARK_MODE_SET, false);
        
        boolean isDarkMode;
        if (userHasSetPreference) {
            // Use saved preference
            isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false);
        } else {
            // Follow system default
            int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            isDarkMode = (currentNightMode == Configuration.UI_MODE_NIGHT_YES);
        }
        
        switchDarkMode.setChecked(isDarkMode);

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Mark that user has set a preference
            prefs.edit()
                .putBoolean(KEY_DARK_MODE_SET, true)
                .putBoolean(KEY_DARK_MODE, isChecked)
                .apply();

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });
    }
}

