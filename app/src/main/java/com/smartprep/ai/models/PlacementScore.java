package com.smartprep.ai.models;

import java.io.Serializable;

public class PlacementScore implements Serializable {
    private String id;
    private String subject;
    private float percentage;
    private long lastUpdated;

    public PlacementScore() {
    }

    public PlacementScore(String subject, float percentage, long lastUpdated) {
        this.subject = subject;
        this.percentage = percentage;
        this.lastUpdated = lastUpdated;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public float getPercentage() {
        return percentage;
    }

    public void setPercentage(float percentage) {
        this.percentage = percentage;
    }

    public long getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(long lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
