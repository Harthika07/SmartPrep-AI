package com.smartprep.ai.models;

import java.io.Serializable;

public class DistractionEntry implements Serializable {
    private String id;
    private String appName;
    private int minutes;
    private String date;

    public DistractionEntry() {
    }

    public DistractionEntry(String appName, int minutes, String date) {
        this.appName = appName;
        this.minutes = minutes;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
