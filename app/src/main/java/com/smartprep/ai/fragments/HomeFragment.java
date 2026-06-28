package com.smartprep.ai.fragments;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.smartprep.ai.R;
import com.smartprep.ai.activities.AddSubjectActivity;
import com.smartprep.ai.activities.LoginActivity;
import com.smartprep.ai.adapters.ChatAdapter;
import com.smartprep.ai.databinding.FragmentHomeBinding;
import com.smartprep.ai.models.ChatMessage;
import com.smartprep.ai.models.MoodEntry;
import com.smartprep.ai.models.PlacementScore;
import com.smartprep.ai.models.Task;
import com.smartprep.ai.models.VivaQuestion;
import com.smartprep.ai.utils.BurnoutDetector;
import com.smartprep.ai.utils.Constants;
import com.smartprep.ai.utils.DateUtils;
import com.smartprep.ai.utils.FirestoreHelper;
import com.smartprep.ai.utils.GeminiHelper;
import java.util.List;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private FirestoreHelper firestoreHelper;
    private GeminiHelper geminiHelper;
    private BurnoutDetector burnoutDetector;
    private SharedPreferences prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        firestoreHelper = FirestoreHelper.getInstance();
        geminiHelper = new GeminiHelper(requireContext());
        burnoutDetector = new BurnoutDetector();
        prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, 0);

        if (binding == null || !isAdded()) return;

        String userName = FirebaseAuth.getInstance().getCurrentUser() != null
                && FirebaseAuth.getInstance().getCurrentUser().getDisplayName() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getDisplayName()
                : "Student";
        binding.tvGreeting.setText(getString(R.string.greeting_format, userName));

        binding.cardMood.setOnClickListener(v -> showMoodDialog());
        binding.btnAddSubject.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddSubjectActivity.class)));
        binding.cardChatbot.setOnClickListener(v -> showChatbotDialog());
        binding.btnLogout.setOnClickListener(v -> logout());

        loadDashboardData();
    }

    private void logout() {
        if (!isAdded()) return;

        FirebaseAuth.getInstance().signOut();
        if (prefs != null) {
            prefs.edit().clear().apply();
        }

        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    private void loadDashboardData() {
        if (binding == null || !isAdded()) return;

        String today = DateUtils.today();

        firestoreHelper.getTasksByDate(today, new FirestoreHelper.FirestoreListCallback<Task>() {
            @Override
            public void onSuccess(List<Task> result) {
                if (binding == null || !isAdded()) return;
                int total = result.size();
                int completed = 0;
                float studyHours = 0;
                for (Task t : result) {
                    if (t.isCompleted()) {
                        completed++;
                        studyHours += t.getEstimatedHours();
                    }
                }
                binding.tvTasksToday.setText(String.valueOf(total));
                binding.tvCompleted.setText(String.valueOf(completed));
                binding.tvStudyTime.setText(getString(R.string.hours_format, studyHours));
            }

            @Override
            public void onError(String error) { }
        });

        int streak = prefs.getInt(Constants.KEY_STUDY_STREAK, 0);
        if (binding != null && isAdded()) {
            binding.tvStreak.setText(String.valueOf(streak));
        }

        firestoreHelper.getTasks(new FirestoreHelper.FirestoreListCallback<Task>() {
            @Override
            public void onSuccess(List<Task> result) {
                if (binding == null || !isAdded()) return;
                int missed = 0;
                float totalHours = 0;
                for (Task t : result) {
                    if (t.isMissed()) missed++;
                    if (t.isCompleted()) totalHours += t.getEstimatedHours();
                }
                float avgHours = totalHours / 7f;
                loadBurnoutMeter(avgHours, missed);
            }

            @Override
            public void onError(String error) { }
        });

        firestoreHelper.getPlacementScores(new FirestoreHelper.FirestoreListCallback<PlacementScore>() {
            @Override
            public void onSuccess(List<PlacementScore> result) {
                if (binding == null || !isAdded()) return;
                float overall = 0;
                if (!result.isEmpty()) {
                    for (PlacementScore s : result) overall += s.getPercentage();
                    overall /= result.size();
                }
                binding.tvPlacementScore.setText(
                        getString(R.string.percent_format, (int) overall));
                binding.progressPlacement.setProgress((int) overall);
            }

            @Override
            public void onError(String error) { }
        });

        firestoreHelper.getMoodByDate(today, new FirestoreHelper.FirestoreListCallback<MoodEntry>() {
            @Override
            public void onSuccess(List<MoodEntry> result) {
                if (binding == null || !isAdded()) return;
                if (!result.isEmpty()) {
                    binding.tvMoodStatus.setText(
                            result.get(result.size() - 1).getMood());
                } else {
                    binding.tvMoodStatus.setText(R.string.tap_to_check_in);
                }
            }

            @Override
            public void onError(String error) {
                if (binding == null || !isAdded()) return;
                binding.tvMoodStatus.setText(R.string.tap_to_check_in);
            }
        });

        loadDailyViva();
        loadAiSuggestion();
    }

    private void loadBurnoutMeter(float avgHours, int missedTasks) {
        if (binding == null || !isAdded()) return;
        firestoreHelper.getMoodEntries(new FirestoreHelper.FirestoreListCallback<MoodEntry>() {
            @Override
            public void onSuccess(List<MoodEntry> result) {
                if (binding == null || !isAdded()) return;
                BurnoutDetector.BurnoutResult burnout =
                        burnoutDetector.calculateBurnoutRisk(
                                avgHours, missedTasks, result);
                binding.progressBurnout.setProgress(burnout.score);
                binding.tvBurnoutLevel.setText(burnout.level.name());
                binding.tvBurnoutMessage.setText(burnout.message);
            }

            @Override
            public void onError(String error) { }
        });
    }

    private void loadDailyViva() {
        if (binding == null || !isAdded()) return;
        firestoreHelper.getVivaQuestions(
                new FirestoreHelper.FirestoreListCallback<VivaQuestion>() {
                    @Override
                    public void onSuccess(List<VivaQuestion> result) {
                        if (binding == null || !isAdded()) return;
                        if (!result.isEmpty()) {
                            VivaQuestion q = result.get(0);
                            binding.tvVivaQuestion.setText(q.getQuestion());
                            binding.tvVivaSubject.setText(q.getSubject());
                        } else {
                            geminiHelper.generateVivaQuestions("Java",
                                    new GeminiHelper.GeminiCallback() {
                                        @Override
                                        public void onSuccess(String response) {
                                            if (binding == null || !isAdded()) return;
                                            binding.tvVivaQuestion.setText(
                                                    response.length() > 200
                                                            ? response.substring(0, 200) + "..."
                                                            : response);
                                            binding.tvVivaSubject.setText("Java");
                                        }

                                        @Override
                                        public void onError(String error) {
                                            if (binding == null || !isAdded()) return;
                                            binding.tvVivaQuestion.setText(
                                                    R.string.viva_default_question);
                                        }
                                    });
                        }
                    }

                    @Override
                    public void onError(String error) {
                        if (binding == null || !isAdded()) return;
                        binding.tvVivaQuestion.setText(R.string.viva_default_question);
                    }
                });
    }

    private void loadAiSuggestion() {
        if (binding == null || !isAdded()) return;
        binding.tvAiSuggestion.setText(R.string.loading);
        geminiHelper.detectBurnout(6f, 2, 1, new GeminiHelper.GeminiCallback() {
            @Override
            public void onSuccess(String response) {
                if (binding == null || !isAdded()) return;
                binding.tvAiSuggestion.setText(
                        response.length() > 300
                                ? response.substring(0, 300) + "..."
                                : response);
            }

            @Override
            public void onError(String error) {
                if (binding == null || !isAdded()) return;
                binding.tvAiSuggestion.setText(R.string.ai_suggestion_default);
            }
        });
    }

    private void showMoodDialog() {
        if (!isAdded()) return;
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_mood);

        MaterialButton btnHappy = dialog.findViewById(R.id.btnMoodHappy);
        MaterialButton btnNeutral = dialog.findViewById(R.id.btnMoodNeutral);
        MaterialButton btnStressed = dialog.findViewById(R.id.btnMoodStressed);
        MaterialButton btnTired = dialog.findViewById(R.id.btnMoodTired);

        View.OnClickListener moodClick = v -> {
            String mood = ((MaterialButton) v).getText().toString();
            saveMood(mood);
            dialog.dismiss();
        };

        btnHappy.setOnClickListener(moodClick);
        btnNeutral.setOnClickListener(moodClick);
        btnStressed.setOnClickListener(moodClick);
        btnTired.setOnClickListener(moodClick);
        dialog.show();
    }

    private void saveMood(String mood) {
        MoodEntry entry = new MoodEntry(
                mood, DateUtils.today(), System.currentTimeMillis());
        firestoreHelper.saveMoodEntry(entry,
                new FirestoreHelper.FirestoreCallback<String>() {
                    @Override
                    public void onSuccess(String result) {
                        if (binding == null || !isAdded()) return;
                        binding.tvMoodStatus.setText(mood);
                        Toast.makeText(requireContext(),
                                R.string.mood_saved, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded() || getContext() == null) return;
                        Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showChatbotDialog() {
        if (!isAdded()) return;
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_chatbot);
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);

        androidx.recyclerview.widget.RecyclerView rvChat =
                dialog.findViewById(R.id.rvChat);
        android.widget.EditText etMessage =
                dialog.findViewById(R.id.etChatMessage);
        MaterialButton btnSend = dialog.findViewById(R.id.btnSendChat);

        ChatAdapter chatAdapter = new ChatAdapter();
        rvChat.setLayoutManager(
                new androidx.recyclerview.widget.LinearLayoutManager(
                        requireContext()));
        rvChat.setAdapter(chatAdapter);

        firestoreHelper.getChatHistory(
                new FirestoreHelper.FirestoreListCallback<ChatMessage>() {
                    @Override
                    public void onSuccess(List<ChatMessage> result) {
                        if (!dialog.isShowing()) return;
                        chatAdapter.setMessages(result);
                        if (!result.isEmpty()) {
                            rvChat.scrollToPosition(result.size() - 1);
                        }
                    }

                    @Override
                    public void onError(String error) { }
                });

        btnSend.setOnClickListener(v -> {
            String msg = etMessage.getText().toString().trim();
            if (msg.isEmpty()) return;

            ChatMessage userMsg = new ChatMessage(
                    msg, true, System.currentTimeMillis());
            chatAdapter.addMessage(userMsg);
            firestoreHelper.saveChatMessage(userMsg,
                    new FirestoreHelper.FirestoreCallback<String>() {
                        @Override
                        public void onSuccess(String result) { }

                        @Override
                        public void onError(String error) { }
                    });
            etMessage.setText("");

            geminiHelper.chatWithBuddy(msg, chatAdapter.getMessages(),
                    new GeminiHelper.GeminiCallback() {
                        @Override
                        public void onSuccess(String response) {
                            if (!dialog.isShowing()) return;
                            ChatMessage botMsg = new ChatMessage(
                                    response, false, System.currentTimeMillis());
                            chatAdapter.addMessage(botMsg);
                            firestoreHelper.saveChatMessage(botMsg,
                                    new FirestoreHelper.FirestoreCallback<String>() {
                                        @Override
                                        public void onSuccess(String result) { }

                                        @Override
                                        public void onError(String error) { }
                                    });
                            rvChat.scrollToPosition(chatAdapter.getItemCount() - 1);
                        }

                        @Override
                        public void onError(String error) {
                            if (!dialog.isShowing() || !isAdded()
                                    || getContext() == null) return;
                            Toast.makeText(getContext(),
                                    error, Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (geminiHelper != null) geminiHelper.shutdown();
        binding = null;
    }
}