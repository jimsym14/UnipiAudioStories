package com.example.unipiaudiostories;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import com.example.unipiaudiostories.helpers.LocaleHelper;
import com.example.unipiaudiostories.helpers.StatsManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PlayerActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private TextView tvTitle;
    private TextView tvContent;
    private TextView tvInfo;
    private TextView tvSpeed;
    private TextView tvVoice;
    private ImageView ivStoryImage;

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
    private String storyImageUrl;
    private String storyAuthor;
    private int storyYear;

    private StatsManager statsManager;

    private final float[] speedValues = {0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f};
    private final String[] speedLabels = {"0.5x", "0.75x", "1.0x", "1.25x", "1.5x", "2.0x"};
    // προεπιλογη 1.0x
    private int currentSpeedIndex = 2;

    private List<Voice> availableVoices = new ArrayList<>();
    private List<String> voiceNames = new ArrayList<>();
    private int currentVoiceIndex = -1;

    private ActivityResultLauncher<Intent> speechLauncher;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.applySavedLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        getIntentData();
        initViews();
        setupToolbar();
        displayStoryData();
        initTextToSpeech();
        setupButtons();
        setupVoiceCommand();

        statsManager = new StatsManager(this);
    }

    private void getIntentData() {
        storyId = getIntent().getStringExtra("story_id");
        storyTitle = getIntent().getStringExtra("story_title");
        storyContent = getIntent().getStringExtra("story_content");
        storyImageUrl = getIntent().getStringExtra("story_image");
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
        ivStoryImage = findViewById(R.id.ivStoryImage);
    }

    private void setupToolbar() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void displayStoryData() {
        tvTitle.setText(storyTitle);
        tvContent.setText(storyContent);

        // συνδυασμος συγγραφεα και ετους στο info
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

        if (storyImageUrl != null && !storyImageUrl.isEmpty()) {
            Glide.with(this)
                    .load(storyImageUrl)
                    .placeholder(R.drawable.placeholder_story)
                    .into(ivStoryImage);
        }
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
                tts.setSpeechRate(speedValues[currentSpeedIndex]);
                loadAvailableVoices();
                setupUtteranceListener();
            }
        } else {
            Toast.makeText(this, R.string.tts_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void loadAvailableVoices() {
        Set<Voice> voices = tts.getVoices();
        if (voices != null) {
            availableVoices.clear();
            voiceNames.clear();

            voiceNames.add(getString(R.string.default_voice));

            // φιλτραρισμα μονο για αγγλικες φωνες χωρις internet
            List<Voice> filtered = new ArrayList<>();
            for (Voice voice : voices) {
                if (voice.getLocale().getLanguage().equals("en") && !voice.isNetworkConnectionRequired()) {
                    filtered.add(voice);
                }
            }

            // ταξινομηση ανα χωρα
            Collections.sort(filtered, (a, b) -> {
                String ca = a.getLocale().getCountry(); 
                String cb = b.getLocale().getCountry();
                return ca.compareTo(cb);
            });

            availableVoices.addAll(filtered);

            HashMap<String, Integer> countryCount = new HashMap<>();
            for (Voice voice : filtered) {
                String country = voice.getLocale().getCountry();
                if (country.isEmpty()) country = "EN";

                int count = countryCount.getOrDefault(country, 0) + 1;
                countryCount.put(country, count);

                if (count == 1) {
                    voiceNames.add(country);
                } else {
                    voiceNames.add(country + " " + count);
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
                tts.stop();
                isPlaying = false;
            } else {
                playStory();
            }
            updatePlayPauseButton();
        });

        btnSpeedLayout.setOnClickListener(v -> showSpeedDialog());
        btnVoiceLayout.setOnClickListener(v -> showVoiceDialog());
    }

    private void showSpeedDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.select_speed);
        builder.setSingleChoiceItems(speedLabels, currentSpeedIndex, (dialog, which) -> {
            currentSpeedIndex = which;
            tts.setSpeechRate(speedValues[which]);
            tvSpeed.setText(speedLabels[which]);

            // αν παιζει ηδη, επανεκκινηση για αμεση εφαρμογη ταχυτητας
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

        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<String>(
                this, android.R.layout.simple_list_item_single_choice, voiceArray) {
            @Override
            public android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
                android.view.View view = super.getView(position, convertView, parent);
                if (view instanceof android.widget.CheckedTextView) {
                    ((android.widget.CheckedTextView) view).setTextSize(14);
                    view.setPadding(48, 16, 48, 16);
                }
                return view;
            }
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.select_voice);
        builder.setSingleChoiceItems(adapter, selectedIndex, (dialog, which) -> {
            currentVoiceIndex = which;

            if (which == 0) {
                tts.setVoice(null);
                tvVoice.setText(R.string.default_voice);
            } else {
                Voice selectedVoice = availableVoices.get(which - 1);
                tts.setVoice(selectedVoice);
                tvVoice.setText(voiceNames.get(which));
            }

            dialog.dismiss();
        });

        AlertDialog dlg = builder.show();
        if (dlg.getWindow() != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.6);
            int height = (int) (getResources().getDisplayMetrics().heightPixels * 0.6);
            dlg.getWindow().setLayout(width, height);
        }
    }

    private void playStory() {
        if (storyContent != null && !storyContent.isEmpty()) {
            statsManager.incrementPlayCount(storyId);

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

    private void setupVoiceCommand() {
        speechLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        java.util.ArrayList<String> results = result.getData()
                                .getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                        if (results != null && !results.isEmpty()) {
                            handleVoiceCommand(results.get(0).toLowerCase());
                        }
                    }
                }
        );

        ImageButton btnMic = findViewById(R.id.btnMic);
        btnMic.setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            String lang = LocaleHelper.getSavedLanguage(this);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang);
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_prompt));
            try {
                speechLauncher.launch(intent);
            } catch (Exception e) {
                Toast.makeText(this, R.string.voice_not_supported, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleVoiceCommand(String command) {
        String play = getString(R.string.play).toLowerCase();
        String stop = getString(R.string.stop).toLowerCase();
        String home = getString(R.string.home).toLowerCase();

        if (command.contains(play)) {
            if (!isPlaying) {
                playStory();
            }
        } else if (command.contains(stop)) {
            if (isPlaying) {
                tts.stop();
                isPlaying = false;
                updatePlayPauseButton();
            }
        } else if (command.contains(home)) {
            finish();
        } else {
            Toast.makeText(this, R.string.voice_unknown, Toast.LENGTH_SHORT).show();
        }
    }
}
