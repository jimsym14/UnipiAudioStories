package com.example.unipiaudiostories.models;

public class StoryStats {

    private String title;
    private int playCount;

    public StoryStats(String title, int playCount) {
        this.title = title;
        this.playCount = playCount;
    }

    public String getTitle() {
        return title;
    }

    public int getPlayCount() {
        return playCount;
    }
}
