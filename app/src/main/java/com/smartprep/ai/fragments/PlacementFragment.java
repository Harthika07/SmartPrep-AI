package com.smartprep.ai.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.smartprep.ai.R;
import com.smartprep.ai.databinding.FragmentPlacementBinding;
import com.smartprep.ai.models.PlacementScore;
import com.smartprep.ai.utils.Constants;
import com.smartprep.ai.utils.FirestoreHelper;
import com.smartprep.ai.utils.GeminiHelper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlacementFragment extends Fragment {
    private FragmentPlacementBinding binding;
    private FirestoreHelper firestoreHelper;
    private GeminiHelper geminiHelper;
    private SharedPreferences prefs;

    private static final String[] PLACEMENT_SUBJECTS = {
            "Java", "DBMS", "OS", "CN", "DSA", "Aptitude"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPlacementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        firestoreHelper = FirestoreHelper.getInstance();
        geminiHelper = new GeminiHelper(requireContext());
        prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, 0);

        binding.btnGenerateCountdown.setOnClickListener(v -> generateCountdownPlan());
        binding.btnDetectWeakness.setOnClickListener(v -> detectWeakness());

        loadPlacementScores();
        updateCountdown();
    }

    private void loadPlacementScores() {
        firestoreHelper.getPlacementScores(new FirestoreHelper.FirestoreListCallback<PlacementScore>() {
            @Override
            public void onSuccess(List<PlacementScore> result) {
                Map<String, Float> scoreMap = new HashMap<>();
                for (PlacementScore s : result) {
                    scoreMap.put(s.getSubject(), s.getPercentage());
                }

                setProgress(binding.progressJava, scoreMap.get("Java"));
                setProgress(binding.progressDbms, scoreMap.get("DBMS"));
                setProgress(binding.progressOs, scoreMap.get("OS"));
                setProgress(binding.progressCn, scoreMap.get("CN"));
                setProgress(binding.progressDsa, scoreMap.get("DSA"));
                setProgress(binding.progressAptitude, scoreMap.get("Aptitude"));

                float overall = 0;
                int count = 0;
                for (String subject : PLACEMENT_SUBJECTS) {
                    Float score = scoreMap.get(subject);
                    if (score != null) {
                        overall += score;
                        count++;
                    }
                }
                if (count == 0) {
                    initializeDefaultScores();
                } else {
                    overall /= count;
                    binding.progressOverall.setProgress((int) overall);
                    binding.tvOverallScore.setText(getString(R.string.percent_format, (int) overall));
                }
            }

            @Override
            public void onError(String error) {
                initializeDefaultScores();
            }
        });
    }

    private void initializeDefaultScores() {
        for (String subject : PLACEMENT_SUBJECTS) {
            PlacementScore score = new PlacementScore(subject, 30f, System.currentTimeMillis());
            firestoreHelper.savePlacementScore(score, new FirestoreHelper.FirestoreCallback<String>() {
                @Override
                public void onSuccess(String result) { }

                @Override
                public void onError(String error) { }
            });
        }
        binding.progressJava.setProgress(30);
        binding.progressDbms.setProgress(30);
        binding.progressOs.setProgress(30);
        binding.progressCn.setProgress(30);
        binding.progressDsa.setProgress(30);
        binding.progressAptitude.setProgress(30);
        binding.progressOverall.setProgress(30);
        binding.tvOverallScore.setText(getString(R.string.percent_format, 30));
    }

    private void setProgress(android.widget.ProgressBar bar, Float value) {
        bar.setProgress(value != null ? value.intValue() : 0);
    }

    private void updateCountdown() {
        String interviewDate = prefs.getString(Constants.KEY_PLACEMENT_INTERVIEW_DATE, "2026-08-01");
        binding.tvInterviewDate.setText(interviewDate);
        int daysRemaining = com.smartprep.ai.utils.DateUtils.daysBetween(
                com.smartprep.ai.utils.DateUtils.today(), interviewDate);
        binding.tvDaysRemaining.setText(getString(R.string.days_remaining_format, daysRemaining));
    }

    private void generateCountdownPlan() {
        String interviewDate = prefs.getString(Constants.KEY_PLACEMENT_INTERVIEW_DATE, "2026-08-01");
        int days = com.smartprep.ai.utils.DateUtils.daysBetween(
                com.smartprep.ai.utils.DateUtils.today(), interviewDate);

        binding.tvCountdownPlan.setText(R.string.generating_plan);
        geminiHelper.generateCountdownPlan(Math.max(days, 1), new GeminiHelper.GeminiCallback() {
            @Override
            public void onSuccess(String response) {
                if (isAdded()) {
                    binding.tvCountdownPlan.setText(response);
                }
            }

            @Override
            public void onError(String error) {
                if (isAdded()) {
                    binding.tvCountdownPlan.setText(error);
                }
            }
        });
    }

    private void detectWeakness() {
        binding.tvWeaknessResults.setText(R.string.analyzing);

        firestoreHelper.getPlacementScores(new FirestoreHelper.FirestoreListCallback<PlacementScore>() {
            @Override
            public void onSuccess(List<PlacementScore> result) {
                StringBuilder data = new StringBuilder();
                for (PlacementScore s : result) {
                    data.append(s.getSubject()).append(": ").append(s.getPercentage()).append("%\n");
                }

                geminiHelper.detectWeakness(data.toString(), new GeminiHelper.GeminiCallback() {
                    @Override
                    public void onSuccess(String response) {
                        if (isAdded()) {
                            binding.tvWeaknessResults.setText(response);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        if (isAdded()) {
                            binding.tvWeaknessResults.setText(error);
                        }
                    }
                });
            }

            @Override
            public void onError(String error) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (geminiHelper != null) geminiHelper.shutdown();
        binding = null;
    }
}
