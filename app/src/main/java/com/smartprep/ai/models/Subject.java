package com.smartprep.ai.models;

import java.io.Serializable;

public class Subject implements Serializable {
    private String id;
    private String name;
    private String examDate;
    private int totalTopics;
    private String difficulty;
    private int completedTopics;

    public Subject() {
    }

    public Subject(String name, String examDate, int totalTopics, String difficulty, int completedTopics) {
        this.name = name;
        this.examDate = examDate;
        this.totalTopics = totalTopics;
        this.difficulty = difficulty;
        this.completedTopics = completedTopics;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExamDate() {
        return examDate;
    }

    public void setExamDate(String examDate) {
        this.examDate = examDate;
    }

    public int getTotalTopics() {
        return totalTopics;
    }

    public void setTotalTopics(int totalTopics) {
        this.totalTopics = totalTopics;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public int getCompletedTopics() {
        return completedTopics;
    }

    public void setCompletedTopics(int completedTopics) {
        this.completedTopics = completedTopics;
    }

    public float getCompletionPercentage() {
        if (totalTopics == 0) return 0f;
        return (completedTopics * 100f) / totalTopics;
    }
}
