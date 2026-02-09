package com.example.unipiaudiostories.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.unipiaudiostories.R;
import com.example.unipiaudiostories.models.Story;

import java.util.List;

/**
 * Adapter για τη λίστα ιστοριών στο RecyclerView
 */
public class StoryAdapter extends RecyclerView.Adapter<StoryAdapter.StoryViewHolder> {

    private List<Story> storyList;
    private OnStoryClickListener listener;

    // Interface για το click event
    public interface OnStoryClickListener {
        void onStoryClick(Story story);
    }

    public StoryAdapter(List<Story> storyList, OnStoryClickListener listener) {
        this.storyList = storyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Φουσκώνουμε το layout του κάθε item
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_story, parent, false);
        return new StoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StoryViewHolder holder, int position) {
        Story story = storyList.get(position);

        // Βάζουμε τα δεδομένα στα views
        holder.tvTitle.setText(story.getTitle());
        holder.tvAuthor.setText(story.getAuthor());
        holder.tvYear.setText(String.valueOf(story.getYear()));

        // Φορτώνουμε την εικόνα με Glide
        if (story.getImageUrl() != null && !story.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(story.getImageUrl())
                    .placeholder(R.drawable.placeholder_story)
                    .error(R.drawable.placeholder_story)
                    .into(holder.ivThumbnail);
        }

        // Όταν πατάει ο χρήστης, ενημερώνουμε τον listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onStoryClick(story);
            }
        });
    }

    @Override
    public int getItemCount() {
        return storyList != null ? storyList.size() : 0;
    }

    // Μέθοδος για να ανανεώνουμε τη λίστα
    public void updateList(List<Story> newList) {
        this.storyList = newList;
        notifyDataSetChanged();
    }

    // ViewHolder class
    static class StoryViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail;
        TextView tvTitle;
        TextView tvAuthor;
        TextView tvYear;

        public StoryViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvYear = itemView.findViewById(R.id.tvYear);
        }
    }
}
