package com.smartprep.ai.utils;

public class ForgettingCurveCalculator {

    private static final double RETENTION_STABILITY = 1.25;
    private static final double REVISION_BOOST = 0.3;

    /**
     * Ebbinghaus forgetting curve: R = e^(-t/S)
     * R = retention (0-1), t = time in days, S = memory stability factor
     */
    public double calculateRetention(int daysSinceStudy) {
        if (daysSinceStudy <= 0) return 1.0;
        return Math.exp(-daysSinceStudy / RETENTION_STABILITY);
    }

    public int getRetentionPercentage(int daysSinceStudy) {
        return (int) Math.round(calculateRetention(daysSinceStudy) * 100);
    }

    public boolean needsRevision(int daysSinceStudy, int thresholdPercent) {
        return getRetentionPercentage(daysSinceStudy) < thresholdPercent;
    }

    public int getRecommendedRevisionDay(int lastStudyDay) {
        int[] revisionIntervals = {1, 3, 7, 14, 30};
        for (int interval : revisionIntervals) {
            if (calculateRetention(interval) <= 0.7) {
                return lastStudyDay + interval;
            }
        }
        return lastStudyDay + 30;
    }

    public double calculateRetentionAfterRevision(int daysSinceStudy, int revisionCount) {
        double base = calculateRetention(daysSinceStudy);
        double boost = revisionCount * REVISION_BOOST;
        return Math.min(1.0, base + boost);
    }

    public String getRevisionUrgency(int daysSinceStudy) {
        int retention = getRetentionPercentage(daysSinceStudy);
        if (retention < 30) {
            return "Urgent — memory fading fast!";
        } else if (retention < 50) {
            return "High — revise today";
        } else if (retention < 70) {
            return "Moderate — schedule revision soon";
        } else {
            return "Low — retention still good";
        }
    }

    public int estimateDaysUntilForgotten(int targetRetentionPercent) {
        double target = targetRetentionPercent / 100.0;
        if (target >= 1.0) return 0;
        if (target <= 0) return 365;
        double days = -RETENTION_STABILITY * Math.log(target);
        return (int) Math.ceil(days);
    }
}
