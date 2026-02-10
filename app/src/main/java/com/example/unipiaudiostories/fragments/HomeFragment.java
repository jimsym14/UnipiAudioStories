package com.example.unipiaudiostories.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.unipiaudiostories.PlayerActivity;
import com.example.unipiaudiostories.R;
import com.example.unipiaudiostories.adapters.StoryAdapter;
import com.example.unipiaudiostories.models.Story;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment implements StoryAdapter.OnStoryClickListener {

    private RecyclerView rvStories;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private StoryAdapter adapter;
    private List<Story> storyList;
    private DatabaseReference databaseRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupRecyclerView();
        loadStoriesFromFirebase();
    }

    private void initViews(View view) {
        rvStories = view.findViewById(R.id.rvStories);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmpty = view.findViewById(R.id.tvEmpty);
    }

    private void setupRecyclerView() {
        storyList = new ArrayList<>();
        adapter = new StoryAdapter(storyList, this);

        // υπολογισμος στηλων αναλογα με το πλατος οθονης
        int screenWidthDp = (int) (getResources().getDisplayMetrics().widthPixels /
                getResources().getDisplayMetrics().density);
        int columns = Math.max(1, screenWidthDp / 360);

        rvStories.setLayoutManager(new GridLayoutManager(requireContext(), columns));
        rvStories.setPadding(16, 0, 16, 0);
        rvStories.setClipToPadding(false);
        rvStories.setAdapter(adapter);
    }

    private void loadStoriesFromFirebase() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        databaseRef = FirebaseDatabase.getInstance().getReference("stories");

        databaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                storyList.clear();

                for (DataSnapshot storySnapshot : snapshot.getChildren()) {
                    Story story = storySnapshot.getValue(Story.class);
                    if (story != null) {
                        // το key του firebase γινεται id της ιστοριας
                        story.setId(storySnapshot.getKey());
                        storyList.add(story);
                    }
                }

                adapter.updateList(storyList);
                progressBar.setVisibility(View.GONE);

                if (storyList.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                tvEmpty.setVisibility(View.VISIBLE);
                if (getContext() != null) {
                    Toast.makeText(getContext(),
                            "Error: " + error.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onStoryClick(Story story) {
        Intent intent = new Intent(requireContext(), PlayerActivity.class);
        intent.putExtra("story_id", story.getId());
        intent.putExtra("story_title", story.getTitle());
        intent.putExtra("story_content", story.getContent());
        intent.putExtra("story_image", story.getImageUrl());
        intent.putExtra("story_author", story.getAuthor());
        intent.putExtra("story_year", story.getYear());
        startActivity(intent);
    }
}
