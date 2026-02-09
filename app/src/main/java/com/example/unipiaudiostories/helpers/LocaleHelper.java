package com.example.unipiaudiostories.helpers;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.util.Locale;

/**
 * Helper class για την αλλαγή γλώσσας της εφαρμογής
 * Υποστηρίζει Αγγλικά, Ελληνικά και Ισπανικά
 */
public class LocaleHelper {

    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_LANGUAGE = "language";
    private static final String DEFAULT_LANGUAGE = "en";

    // Αποθηκεύει τη γλώσσα στις προτιμήσεις
    public static void setLocale(Context context, String languageCode) {
        // Αποθηκεύουμε την επιλογή
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply();

        // Εφαρμόζουμε τη γλώσσα
        updateResources(context, languageCode);
    }

    // Επιστρέφει την αποθηκευμένη γλώσσα
    public static String getSavedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE);
    }

    // Εφαρμόζει την αποθηκευμένη γλώσσα (καλείται στο onCreate κάθε Activity)
    public static Context applySavedLocale(Context context) {
        String language = getSavedLanguage(context);
        return updateResources(context, language);
    }

    // Ανανεώνει τα resources με τη νέα γλώσσα
    private static Context updateResources(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Resources resources = context.getResources();
        Configuration config = new Configuration(resources.getConfiguration());
        config.setLocale(locale);

        return context.createConfigurationContext(config);
    }
}
