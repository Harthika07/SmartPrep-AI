package com.smartprep.ai.models;

import java.io.Serializable;

public class Task implements Serializable {
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_MISSED = "missed";

    private String id;
    private String subjectName;
    private String topic;
    private String date;
    private float estimatedHours;
    private String status;

    public Task() {
        this.status = STATUS_PENDING;
    }

    public Task(String subjectName, String topic, String date, float estimatedHours, String status) {
        this.subjectName = subjectName;
        this.topic = topic;
        this.date = date;
        this.estimatedHours = estimatedHours;
        this.status = status != null ? status : STATUS_PENDING;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public float getEstimatedHours() {
        return estimatedHours;
    }

    public void setEstimatedHours(float estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isPending() {
        return STATUS_PENDING.equals(status);
    }

    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    public boolean isMissed() {
        return STATUS_MISSED.equals(status);
    }
}
