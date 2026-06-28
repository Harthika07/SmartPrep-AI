package com.smartprep.ai.utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.smartprep.ai.models.ChatMessage;
import com.smartprep.ai.models.Subject;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import java.util.concurrent.TimeUnit;

public class GeminiHelper {
    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=";
    private final String apiKey;
    private final OkHttpClient client;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public interface GeminiCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    public GeminiHelper(Context context) {
        apiKey = Constants.GEMINI_API_KEY;
        client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public void generateStudyPlan(List<Subject> subjects, float hours,
                                  int days, GeminiCallback callback) {
        StringBuilder sb = new StringBuilder();
        sb.append("Create a study plan for ").append(days)
                .append(" days with ").append(hours)
                .append(" hours per day. Subjects: ");
        for (Subject s : subjects) {
            sb.append(s.getName()).append(", ");
        }
        sendPrompt(sb.toString(), callback);
    }

    public void adaptPlanForMood(String plan, String mood,
                                 GeminiCallback callback) {
        sendPrompt("Adapt study plan for mood '" + mood + "': " + plan, callback);
    }

    public void detectBurnout(float studyHours, int missedTasks,
                              int moodCount, GeminiCallback callback) {
        sendPrompt("Student studied " + studyHours + " hrs/day, missed "
                + missedTasks + " tasks, " + moodCount
                + " negative moods. Give burnout risk level and 2 tips.", callback);
    }

    public void generateRevisionReminder(String subject,
                                         int daysSinceStudied, GeminiCallback callback) {
        sendPrompt("Write a 2-line revision reminder for " + subject
                + " not studied for " + daysSinceStudied + " days.", callback);
    }

    public void detectWeakness(String performanceData,
                               GeminiCallback callback) {
        sendPrompt("Find top 3 weak topics from: " + performanceData, callback);
    }

    public void generateCountdownPlan(int daysRemaining,
                                      GeminiCallback callback) {
        sendPrompt("Create " + daysRemaining
                + " day placement prep plan for Java, DBMS, OS, CN, DSA. "
                + "Give week by week topics.", callback);
    }

    public void generateDistractionInsight(float studyHours,
                                           float distractionHours, GeminiCallback callback) {
        sendPrompt("Student studied " + studyHours + " hrs but had "
                + distractionHours + " hrs distraction. Give 2 line insight.", callback);
    }

    public void chatWithBuddy(String message, List<ChatMessage> history,
                              GeminiCallback callback) {
        sendPrompt("You are SmartPrep AI Study Buddy. Answer: " + message, callback);
    }

    public void generateVivaQuestions(String subject,
                                      GeminiCallback callback) {
        sendPrompt("Generate 5 interview questions for " + subject
                + " with hints. Format: Q1: [question] Hint: [hint]", callback);
    }

    private void sendPrompt(String prompt, GeminiCallback callback) {
        executor.execute(() -> {
            try {
                JSONObject part = new JSONObject();
                part.put("text", prompt);

                JSONArray parts = new JSONArray();
                parts.put(part);

                JSONObject content = new JSONObject();
                content.put("parts", parts);

                JSONArray contents = new JSONArray();
                contents.put(content);

                JSONObject body = new JSONObject();
                body.put("contents", contents);

                RequestBody requestBody = RequestBody.create(
                        body.toString(),
                        MediaType.parse("application/json"));

                Request request = new Request.Builder()
                        .url(API_URL + apiKey)
                        .post(requestBody)
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful() && response.body() != null) {
                        String responseStr = response.body().string();
                        JSONObject json = new JSONObject(responseStr);
                        String text = json
                                .getJSONArray("candidates")
                                .getJSONObject(0)
                                .getJSONObject("content")
                                .getJSONArray("parts")
                                .getJSONObject(0)
                                .getString("text");
                        mainHandler.post(() -> callback.onSuccess(text));
                    } else {
                        String errorBody = response.body() != null
                                ? response.body().string() : response.message();
                        mainHandler.post(() -> callback.onError(
                                "Error " + response.code() + ": " + errorBody));
                    }
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(
                        e.getMessage() != null ? e.getMessage() : "Network error"));
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }
}