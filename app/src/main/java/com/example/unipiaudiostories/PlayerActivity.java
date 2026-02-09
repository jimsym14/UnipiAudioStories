package com.example.unipiaudiostories;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.unipiaudiostories.helpers.LocaleHelper;
import com.example.unipiaudiostories.helpers.StatsManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PlayerActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private static final String PREFS_NAME = "tts_settings";
    private static final String KEY_SPEED = "tts_speed";
    private static final String KEY_VOICE = "tts_voice";

    private TextView tvTitle;
    private TextView tvContent;
    private TextView tvInfo;
    private TextView tvSpeed;
    private TextView tvVoice;

    private ImageButton btnPlayPause;
    private ImageButton btnBack;
    private LinearLayout btnSpeedLayout;
    private LinearLayout btnVoiceLayout;

    private TextToSpeech tts;
    private boolean isPlaying = false;
    private boolean ttsReady = false;

    private String storyId;
    private String storyTitle;
    private String storyContent;
    private String storyAuthor;
    private int storyYear;

    private StatsManager statsManager;
    private SharedPreferences prefs;

    // Speed options
    private final float[] speedValues = {0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f};
    private final String[] speedLabels = {"0.5x", "0.75x", "1.0x", "1.25x", "1.5x", "2.0x"};
    private int currentSpeedIndex = 2; // Default 1.0x

    // Voice options
    private List<Voice> availableVoices = new ArrayList<>();
    private List<String> voiceNames = new ArrayList<>();
    private int currentVoiceIndex = -1;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.applySavedLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        getIntentData();
        initViews();
        setupToolbar();
        displayStoryData();
        loadSavedPreferences();
        initTextToSpeech();
        setupButtons();

        statsManager = new StatsManager(this);
    }

    private void getIntentData() {
        storyId = getIntent().getStringExtra("story_id");
        storyTitle = getIntent().getStringExtra("story_title");
        storyContent = getIntent().getStringExtra("story_content");
        storyAuthor = getIntent().getStringExtra("story_author");
        storyYear = getIntent().getIntExtra("story_year", 0);
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvTitle = findViewById(R.id.tvTitle);
        tvContent = findViewById(R.id.tvContent);
        tvInfo = findViewById(R.id.tvInfo);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        tvSpeed = findViewById(R.id.tvSpeed);
        tvVoice = findViewById(R.id.tvVoice);
        btnSpeedLayout = findViewById(R.id.btnSpeed);
        btnVoiceLayout = findViewById(R.id.btnVoice);
    }

    private void setupToolbar() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void displayStoryData() {
        tvTitle.setText(storyTitle);
        tvContent.setText(storyContent);
        
        // Build info string with author and year
        StringBuilder info = new StringBuilder();
        if (storyAuthor != null && !storyAuthor.isEmpty()) {
            info.append(storyAuthor);
        }
        if (storyYear > 0) {
            if (info.length() > 0) {
                info.append(" • ");
            }
            info.append(storyYear);
        }
        if (info.length() > 0) {
            tvInfo.setText(info.toString());
        }
    }

    private void loadSavedPreferences() {
        // Load saved speed
        float savedSpeed = prefs.getFloat(KEY_SPEED, 1.0f);
        for (int i = 0; i < speedValues.length; i++) {
            if (speedValues[i] == savedSpeed) {
                currentSpeedIndex = i;
                break;
            }
        }
        tvSpeed.setText(speedLabels[currentSpeedIndex]);
    }

    private void initTextToSpeech() {
        tts = new TextToSpeech(this, this);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(Locale.ENGLISH);

            if (result == TextToSpeech.LANG_MISSING_DATA ||
                    result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, R.string.tts_not_available, Toast.LENGTH_SHORT).show();
            } else {
                ttsReady = true;
                
                // Apply saved speed
                tts.setSpeechRate(speedValues[currentSpeedIndex]);
                
                // Load available voices
                loadAvailableVoices();
                
                setupUtteranceListener();
            }
        } else {
            Toast.makeText(this, R.string.tts_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void loadAvailableVoices() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Set<Voice> voices = tts.getVoices();
            if (voices != null) {
                availableVoices.clear();
                voiceNames.clear();
                
                // Add default option
                voiceNames.add(getString(R.string.default_voice));
                
                for (Voice voice : voices) {
                    // Filter for English voices (or current story language)
                    if (voice.getLocale().getLanguage().equals("en") && 
                        !voice.isNetworkConnectionRequired()) {
                        availableVoices.add(voice);
                        // Create a friendly name
                        String name = voice.getName();
                        if (name.contains("#")) {
                            name = name.substring(name.lastIndexOf("#") + 1);
                        }
                        voiceNames.add(name);
                    }
                }
                
                // Restore saved voice
                String savedVoice = prefs.getString(KEY_VOICE, null);
                if (savedVoice != null) {
                    for (int i = 0; i < availableVoices.size(); i++) {
                        if (availableVoices.get(i).getName().equals(savedVoice)) {
                            currentVoiceIndex = i + 1; // +1 because of "Default" option
                            tts.setVoice(availableVoices.get(i));
                            tvVoice.setText(voiceNames.get(currentVoiceIndex));
                            break;
                        }
                    }
                }
            }
        }
    }

    private void setupUtteranceListener() {
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override
            public void onStart(String utteranceId) {
                runOnUiThread(() -> {
                    isPlaying = true;
                    updatePlayPauseButton();
                });
            }

            @Override
            public void onDone(String utteranceId) {
                runOnUiThread(() -> {
                    isPlaying = false;
                    updatePlayPauseButton();
                });
            }

            @Override
            public void onError(String utteranceId) {
                runOnUiThread(() -> {
                    isPlaying = false;
                    updatePlayPauseButton();
                    Toast.makeText(PlayerActivity.this,
                            R.string.tts_error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void setupButtons() {
        btnPlayPause.setOnClickListener(v -> {
            if (!ttsReady) {
                Toast.makeText(this, R.string.tts_not_available, Toast.LENGTH_SHORT).show();
                return;
            }

            if (isPlaying) {
                // Stop
                tts.stop();
                isPlaying = false;
            } else {
                // Play
                playStory();
            }
            updatePlayPauseButton();
        });

        // Speed button
        btnSpeedLayout.setOnClickListener(v -> showSpeedDialog());

        // Voice button
        btnVoiceLayout.setOnClickListener(v -> showVoiceDialog());
    }

    private void showSpeedDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.select_speed);
        builder.setSingleChoiceItems(speedLabels, currentSpeedIndex, (dialog, which) -> {
            currentSpeedIndex = which;
            float speed = speedValues[which];
            
            // Apply speed
            tts.setSpeechRate(speed);
            tvSpeed.setText(speedLabels[which]);
            
            // Save preference
            prefs.edit().putFloat(KEY_SPEED, speed).apply();
            
            // If currently playing, restart to apply new speed immediately
            if (isPlaying) {
                tts.stop();
                playStory();
            }
            
            dialog.dismiss();
        });
        builder.show();
    }

    private void showVoiceDialog() {
        if (voiceNames.isEmpty()) {
            Toast.makeText(this, R.string.no_voices_available, Toast.LENGTH_SHORT).show();
            return;
        }

        String[] voiceArray = voiceNames.toArray(new String[0]);
        int selectedIndex = currentVoiceIndex >= 0 ? currentVoiceIndex : 0;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.select_voice);
        builder.setSingleChoiceItems(voiceArray, selectedIndex, (dialog, which) -> {
            currentVoiceIndex = which;
            
            if (which == 0) {
                // Default voice
                tts.setVoice(null);
                tvVoice.setText(R.string.default_voice);
                prefs.edit().remove(KEY_VOICE).apply();
            } else {
                // Selected voice (index - 1 because of "Default" option)
                Voice selectedVoice = availableVoices.get(which - 1);
                tts.setVoice(selectedVoice);
                tvVoice.setText(voiceNames.get(which));
                prefs.edit().putString(KEY_VOICE, selectedVoice.getName()).apply();
            }
            
            dialog.dismiss();
        });
        builder.show();
    }

    private void playStory() {
        if (storyContent != null && !storyContent.isEmpty()) {
            // Increment play count
            statsManager.incrementPlayCount(storyId);

            // Play with TTS
            Bundle params = new Bundle();
            tts.speak(storyContent, TextToSpeech.QUEUE_FLUSH, params, "story_utterance");
        }
    }

    private void updatePlayPauseButton() {
        if (isPlaying) {
            btnPlayPause.setImageResource(R.drawable.ic_stop);
        } else {
            btnPlayPause.setImageResource(R.drawable.ic_play);
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
