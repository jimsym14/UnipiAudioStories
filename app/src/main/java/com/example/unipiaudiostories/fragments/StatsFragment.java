package com.example.unipiaudiostories.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.unipiaudiostories.R;
import com.example.unipiaudiostories.adapters.StatsAdapter;
import com.example.unipiaudiostories.helpers.StatsManager;
import com.example.unipiaudiostories.models.Story;
import com.example.unipiaudiostories.models.StoryStats;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StatsFragment extends Fragment {

    private TextView tvTotalPlays;
    private CardView cardFavorite;
    private ImageView ivFavoriteImage;
    private TextView tvFavoriteTitle;
    private TextView tvFavoriteCount;
    private RecyclerView rvStats;
    private TextView tvNoStats;

    private StatsManager statsManager;
    private List<Story> storyList;
    private Map<String, Integer> statsMap;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);

        statsManager = new StatsManager(requireContext());
        storyList = new ArrayList<>();

        loadStats();
        loadStoriesForStats();
    }

    private void initViews(View view) {
        tvTotalPlays = view.findViewById(R.id.tvTotalPlays);
        cardFavorite = view.findViewById(R.id.cardFavorite);
        ivFavoriteImage = view.findViewById(R.id.ivFavoriteImage);
        tvFavoriteTitle = view.findViewById(R.id.tvFavoriteTitle);
        tvFavoriteCount = view.findViewById(R.id.tvFavoriteCount);
        rvStats = view.findViewById(R.id.rvStats);
        tvNoStats = view.findViewById(R.id.tvNoStats);
    }

    private void loadStats() {
        statsMap = statsManager.getAllStats();
        int totalPlays = statsManager.getTotalPlays();
        tvTotalPlays.setText(String.valueOf(totalPlays));

        if (statsMap.isEmpty()) {
            cardFavorite.setVisibility(View.GONE);
            tvNoStats.setVisibility(View.VISIBLE);
            rvStats.setVisibility(View.GONE);
        }
    }

    // χρειαζεται firebase για να παρει τιτλους/εικονες αντιστοιχα στα ids
    private void loadStoriesForStats() {
        DatabaseReference databaseRef = FirebaseDatabase.getInstance().getReference("stories");

        databaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                storyList.clear();

                for (DataSnapshot storySnapshot : snapshot.getChildren()) {
                    Story story = storySnapshot.getValue(Story.class);
                    if (story != null) {
                        story.setId(storySnapshot.getKey());
                        storyList.add(story);
                    }
                }

                displayFavoriteStory();
                setupStatsList();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void displayFavoriteStory() {
        String favoriteId = statsManager.getMostPlayedStoryId();
        if (favoriteId == null) return;

        for (Story story : storyList) {
            if (story.getId().equals(favoriteId)) {
                cardFavorite.setVisibility(View.VISIBLE);
                tvFavoriteTitle.setText(story.getTitle());

                int count = statsManager.getPlayCount(favoriteId);
                tvFavoriteCount.setText(getString(R.string.played_times, count));

                if (story.getImageUrl() != null && !story.getImageUrl().isEmpty()) {
                    Glide.with(this)
                            .load(story.getImageUrl())
                            .placeholder(R.drawable.placeholder_story)
                            .into(ivFavoriteImage);
                }
                break;
            }
        }
    }

    private void setupStatsList() {
        if (statsMap.isEmpty()) return;

        tvNoStats.setVisibility(View.GONE);
        rvStats.setVisibility(View.VISIBLE);

        List<StoryStats> statsList = new ArrayList<>();
        for (Story story : storyList) {
            int count = statsManager.getPlayCount(story.getId());
            if (count > 0) {
                statsList.add(new StoryStats(story.getTitle(), count));
            }
        }

        // ταξινομηση φθινουσα βασει αναπαραγωγων
        statsList.sort((a, b) -> b.getPlayCount() - a.getPlayCount());

        rvStats.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvStats.setAdapter(new StatsAdapter(requireContext(), statsList));
    }
}
