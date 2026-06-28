package com.smartprep.ai.utils;

public final class Constants {
    public static final String GEMINI_API_KEY = "AIzaSyBKejBbtXgSqpPEQF2biy894r9FeYJR-EU";
    public static final String GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/";
    public static final String PREFS_NAME = "smartprep_prefs";
    public static final String KEY_STUDY_STREAK = "study_streak";
    public static final String KEY_LAST_STUDY_DATE = "last_study_date";
    public static final String KEY_TODAY_STUDY_MINUTES = "today_study_minutes";
    public static final String KEY_PLACEMENT_INTERVIEW_DATE = "placement_interview_date";

    public static final String CHANNEL_REMINDERS = "study_reminders";
    public static final String CHANNEL_REVISION = "revision_reminders";
    public static final String CHANNEL_BURNOUT = "burnout_alerts";
    public static final String CHANNEL_GENERAL = "general_notifications";

    public static final int NOTIFICATION_ID_REVISION = 1001;
    public static final int NOTIFICATION_ID_BURNOUT = 1002;
    public static final int NOTIFICATION_ID_DAILY = 1003;
    public static final int NOTIFICATION_ID_POMODORO = 1004;

    public static final long POMODORO_WORK_MS = 25 * 60 * 1000L;
    public static final long POMODORO_BREAK_MS = 5 * 60 * 1000L;

    private Constants() {
    }
}