package com.example.unipiaudiostories.helpers;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;

public class StatsManager {

    private static final String PREFS_NAME = "story_stats";
    private static final String KEY_PLAY_COUNT_PREFIX = "play_count_";
    private SharedPreferences prefs;

    public StatsManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void incrementPlayCount(String storyId) {
        int currentCount = getPlayCount(storyId);
        prefs.edit()
                .putInt(KEY_PLAY_COUNT_PREFIX + storyId, currentCount + 1)
                .apply();
    }

    public int getPlayCount(String storyId) {
        return prefs.getInt(KEY_PLAY_COUNT_PREFIX + storyId, 0);
    }

    // Επιστρέφει το ID της ιστορίας με τις περισσότερες αναπαραγωγές
    public String getMostPlayedStoryId() {
        Map<String, ?> allPrefs = prefs.getAll();
        String mostPlayedId = null;
        int maxCount = 0;

        for (Map.Entry<String, ?> entry : allPrefs.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(KEY_PLAY_COUNT_PREFIX)) {
                int count = (Integer) entry.getValue();
                if (count > maxCount) {
                    maxCount = count;
                    mostPlayedId = key.substring(KEY_PLAY_COUNT_PREFIX.length());
                }
            }
        }

        return mostPlayedId;
    }

    // Επιστρέφει όλα τα στατιστικά σε Map
    public Map<String, Integer> getAllStats() {
        Map<String, Integer> stats = new HashMap<>();
        Map<String, ?> allPrefs = prefs.getAll();

        for (Map.Entry<String, ?> entry : allPrefs.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(KEY_PLAY_COUNT_PREFIX)) {
                String storyId = key.substring(KEY_PLAY_COUNT_PREFIX.length());
                stats.put(storyId, (Integer) entry.getValue());
            }
        }

        return stats;
    }

    // Επιστρέφει το σύνολο των αναπαραγωγών
    public int getTotalPlays() {
        int total = 0;
        Map<String, ?> allPrefs = prefs.getAll();

        for (Map.Entry<String, ?> entry : allPrefs.entrySet()) {
            if (entry.getKey().startsWith(KEY_PLAY_COUNT_PREFIX)) {
                total += (Integer) entry.getValue();
            }
        }

        return total;
    }
}
