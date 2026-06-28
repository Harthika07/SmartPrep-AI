package com.smartprep.ai.utils;

import com.smartprep.ai.models.MoodEntry;
import java.util.List;

public class BurnoutDetector {

    public enum RiskLevel {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public static class BurnoutResult {
        public final RiskLevel level;
        public final int score;
        public final String message;

        public BurnoutResult(RiskLevel level, int score, String message) {
            this.level = level;
            this.score = score;
            this.message = message;
        }
    }

    private static final float HIGH_STUDY_THRESHOLD = 10f;
    private static final float MEDIUM_STUDY_THRESHOLD = 7f;
    private static final int MISSED_TASKS_HIGH = 5;
    private static final int MISSED_TASKS_MEDIUM = 3;
    private static final int NEGATIVE_MOOD_HIGH = 4;
    private static final int NEGATIVE_MOOD_MEDIUM = 2;

    public BurnoutResult calculateBurnoutRisk(float avgDailyStudyHours, int missedTasksThisWeek,
                                               List<MoodEntry> recentMoods) {
        int score = 0;

        if (avgDailyStudyHours >= HIGH_STUDY_THRESHOLD) {
            score += 35;
        } else if (avgDailyStudyHours >= MEDIUM_STUDY_THRESHOLD) {
            score += 20;
        }

        if (missedTasksThisWeek >= MISSED_TASKS_HIGH) {
            score += 30;
        } else if (missedTasksThisWeek >= MISSED_TASKS_MEDIUM) {
            score += 15;
        }

        int negativeMoods = countNegativeMoods(recentMoods);
        if (negativeMoods >= NEGATIVE_MOOD_HIGH) {
            score += 35;
        } else if (negativeMoods >= NEGATIVE_MOOD_MEDIUM) {
            score += 20;
        }

        RiskLevel level;
        String message;
        if (score >= 75) {
            level = RiskLevel.CRITICAL;
            message = "Critical burnout risk! Take a full rest day and reduce study load immediately.";
        } else if (score >= 50) {
            level = RiskLevel.HIGH;
            message = "High burnout risk detected. Consider lighter sessions and more breaks.";
        } else if (score >= 25) {
            level = RiskLevel.MEDIUM;
            message = "Moderate stress levels. Monitor your mood and sleep quality.";
        } else {
            level = RiskLevel.LOW;
            message = "You're doing great! Keep maintaining a healthy study-life balance.";
        }

        return new BurnoutResult(level, Math.min(score, 100), message);
    }

    public int countNegativeMoods(List<MoodEntry> moods) {
        if (moods == null) return 0;
        int count = 0;
        for (MoodEntry mood : moods) {
            String m = mood.getMood() != null ? mood.getMood().toLowerCase() : "";
            if (m.equals("sad") || m.equals("stressed") || m.equals("anxious")
                    || m.equals("tired") || m.equals("overwhelmed")) {
                count++;
            }
        }
        return count;
    }

    public float getBurnoutPercentage(BurnoutResult result) {
        return result.score;
    }

    public int getColorForLevel(RiskLevel level) {
        switch (level) {
            case CRITICAL:
                return 0xFFE53935;
            case HIGH:
                return 0xFFFF7043;
            case MEDIUM:
                return 0xFFFFCA28;
            case LOW:
            default:
                return 0xFF66BB6A;
        }
    }
}
