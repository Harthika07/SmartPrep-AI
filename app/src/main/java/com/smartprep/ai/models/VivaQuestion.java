package com.smartprep.ai.models;

import java.io.Serializable;

public class VivaQuestion implements Serializable {
    public static final String STATUS_NEW = "new";
    public static final String STATUS_PRACTICED = "practiced";
    public static final String STATUS_MASTERED = "mastered";

    private String id;
    private String question;
    private String hint;
    private String subject;
    private String status;

    public VivaQuestion() {
        this.status = STATUS_NEW;
    }

    public VivaQuestion(String question, String hint, String subject, String status) {
        this.question = question;
        this.hint = hint;
        this.subject = subject;
        this.status = status != null ? status : STATUS_NEW;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
