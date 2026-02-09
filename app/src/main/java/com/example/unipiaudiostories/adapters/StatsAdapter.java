package com.example.unipiaudiostories.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.unipiaudiostories.R;
import com.example.unipiaudiostories.models.StoryStats;

import java.util.List;

public class StatsAdapter extends RecyclerView.Adapter<StatsAdapter.StatsViewHolder> {

    private List<StoryStats> statsList;
    private Context context;

    public StatsAdapter(Context context, List<StoryStats> statsList) {
        this.context = context;
        this.statsList = statsList;
    }

    @NonNull
    @Override
    public StatsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_stats, parent, false);
        return new StatsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StatsViewHolder holder, int position) {
        StoryStats stats = statsList.get(position);
        holder.tvStoryTitle.setText(stats.getTitle());
        holder.tvPlayCount.setText(context.getString(R.string.played_times, stats.getPlayCount()));
    }

    @Override
    public int getItemCount() {
        return statsList.size();
    }

    static class StatsViewHolder extends RecyclerView.ViewHolder {
        TextView tvStoryTitle;
        TextView tvPlayCount;

        StatsViewHolder(View itemView) {
            super(itemView);
            tvStoryTitle = itemView.findViewById(R.id.tvStoryTitle);
            tvPlayCount = itemView.findViewById(R.id.tvPlayCount);
        }
    }
}
