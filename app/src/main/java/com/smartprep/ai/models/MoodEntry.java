package com.smartprep.ai.models;

import java.io.Serializable;

public class MoodEntry implements Serializable {
    private String id;
    private String mood;
    private String date;
    private long timestamp;

    public MoodEntry() {
    }

    public MoodEntry(String mood, String date, long timestamp) {
        this.mood = mood;
        this.date = date;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMood() {
        return mood;
    }

    public void setMood(String mood) {
        this.mood = mood;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
