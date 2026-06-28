package com.smartprep.ai.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.smartprep.ai.R;
import com.smartprep.ai.databinding.FragmentAnalyticsBinding;
import com.smartprep.ai.models.DistractionEntry;
import com.smartprep.ai.models.MoodEntry;
import com.smartprep.ai.models.Subject;
import com.smartprep.ai.models.Task;
import com.smartprep.ai.utils.DateUtils;
import com.smartprep.ai.utils.FirestoreHelper;
import com.smartprep.ai.utils.GeminiHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsFragment extends Fragment {
    private FragmentAnalyticsBinding binding;
    private FirestoreHelper firestoreHelper;
    private GeminiHelper geminiHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAnalyticsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        firestoreHelper = FirestoreHelper.getInstance();
        geminiHelper = new GeminiHelper(requireContext());

        setupCharts();
        loadAnalyticsData();
    }

    private void setupCharts() {
        configureBarChart(binding.chartWeeklyHours);
        configurePieChart(binding.chartSubjectCompletion);
        configureLineChart(binding.chartMoodProductivity);
        configurePieChart(binding.chartStudyDistraction);
    }

    private void configureBarChart(BarChart chart) {
        chart.getDescription().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.getAxisRight().setEnabled(false);
        chart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chart.getXAxis().setGranularity(1f);
        chart.setFitBars(true);
    }

    private void configurePieChart(PieChart chart) {
        chart.getDescription().setEnabled(false);
        chart.setDrawHoleEnabled(true);
        chart.setHoleRadius(40f);
        chart.setTransparentCircleRadius(45f);
        chart.setEntryLabelTextSize(10f);
    }

    private void configureLineChart(LineChart chart) {
        chart.getDescription().setEnabled(false);
        chart.getAxisRight().setEnabled(false);
        chart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
    }

    private void loadAnalyticsData() {
        loadWeeklyStudyHours();
        loadSubjectCompletion();
        loadMoodProductivity();
        loadStudyVsDistraction();
    }

    private void loadWeeklyStudyHours() {
        firestoreHelper.getStudySessions(new FirestoreHelper.FirestoreListCallback<Map<String, Object>>() {
            @Override
            public void onSuccess(List<Map<String, Object>> result) {
                Map<String, Float> dailyHours = new HashMap<>();
                for (int i = 6; i >= 0; i--) {
                    dailyHours.put(DateUtils.getDateDaysAgo(i), 0f);
                }
                for (Map<String, Object> session : result) {
                    String date = (String) session.get("date");
                    Double hours = (Double) session.get("hours");
                    if (date != null && hours != null && dailyHours.containsKey(date)) {
                        dailyHours.put(date, dailyHours.get(date) + hours.floatValue());
                    }
                }

                List<BarEntry> entries = new ArrayList<>();
                List<String> labels = new ArrayList<>();
                int index = 0;
                for (int i = 6; i >= 0; i--) {
                    String date = DateUtils.getDateDaysAgo(i);
                    entries.add(new BarEntry(index, dailyHours.get(date)));
                    labels.add(DateUtils.getDayName(i));
                    index++;
                }

                BarDataSet dataSet = new BarDataSet(entries, "Study Hours");
                dataSet.setColor(Color.parseColor("#6750A4"));
                BarData barData = new BarData(dataSet);
                barData.setBarWidth(0.6f);
                binding.chartWeeklyHours.setData(barData);
                binding.chartWeeklyHours.getXAxis().setValueFormatter(
                        new IndexAxisValueFormatter(labels));
                binding.chartWeeklyHours.invalidate();
            }

            @Override
            public void onError(String error) { }
        });
    }

    private void loadSubjectCompletion() {
        firestoreHelper.getSubjects(new FirestoreHelper.FirestoreListCallback<Subject>() {
            @Override
            public void onSuccess(List<Subject> result) {
                List<PieEntry> entries = new ArrayList<>();
                for (Subject s : result) {
                    entries.add(new PieEntry(s.getCompletionPercentage(), s.getName()));
                }
                if (entries.isEmpty()) {
                    entries.add(new PieEntry(100f, "No subjects"));
                }

                PieDataSet dataSet = new PieDataSet(entries, "Completion %");
                dataSet.setColors(new int[]{
                        Color.parseColor("#6750A4"),
                        Color.parseColor("#7D5260"),
                        Color.parseColor("#006D3B"),
                        Color.parseColor("#006493"),
                        Color.parseColor("#984061")
                });
                binding.chartSubjectCompletion.setData(new PieData(dataSet));
                binding.chartSubjectCompletion.invalidate();
            }

            @Override
            public void onError(String error) { }
        });
    }

    private void loadMoodProductivity() {
        firestoreHelper.getMoodEntries(new FirestoreHelper.FirestoreListCallback<MoodEntry>() {
            @Override
            public void onSuccess(List<MoodEntry> moods) {
                firestoreHelper.getTasks(new FirestoreHelper.FirestoreListCallback<Task>() {
                    @Override
                    public void onSuccess(List<Task> tasks) {
                        List<Entry> entries = new ArrayList<>();
                        for (int i = 0; i < Math.min(moods.size(), 7); i++) {
                            MoodEntry m = moods.get(i);
                            int moodScore = getMoodScore(m.getMood());
                            int completed = 0;
                            for (Task t : tasks) {
                                if (t.isCompleted()) completed++;
                            }
                            float productivity = tasks.isEmpty() ? 0 :
                                    (completed * 100f / tasks.size());
                            entries.add(new Entry(i,
                                    moodScore * 10 + productivity / 10));
                        }

                        if (entries.isEmpty()) {
                            entries.add(new Entry(0, 50));
                        }

                        LineDataSet dataSet = new LineDataSet(entries,
                                "Mood vs Productivity");
                        dataSet.setColor(Color.parseColor("#006493"));
                        dataSet.setCircleColor(Color.parseColor("#6750A4"));
                        dataSet.setLineWidth(2f);
                        binding.chartMoodProductivity.setData(
                                new LineData(dataSet));
                        binding.chartMoodProductivity.invalidate();
                    }

                    @Override
                    public void onError(String error) { }
                });
            }

            @Override
            public void onError(String error) { }
        });
    }

    private int getMoodScore(String mood) {
        if (mood == null) return 5;
        switch (mood.toLowerCase()) {
            case "happy": return 9;
            case "neutral": return 6;
            case "stressed": return 3;
            case "tired": return 4;
            default: return 5;
        }
    }

    private void loadStudyVsDistraction() {
        firestoreHelper.getStudySessions(
                new FirestoreHelper.FirestoreListCallback<Map<String, Object>>() {
                    @Override
                    public void onSuccess(List<Map<String, Object>> sessions) {
                        final float[] totalStudy = {0f};
                        for (Map<String, Object> s : sessions) {
                            Double hours = (Double) s.get("hours");
                            if (hours != null) totalStudy[0] += hours.floatValue();
                        }

                        firestoreHelper.getDistractionEntries(
                                new FirestoreHelper.FirestoreListCallback<DistractionEntry>() {
                                    @Override
                                    public void onSuccess(List<DistractionEntry> distractions) {
                                        final float[] totalDistraction = {0f};
                                        for (DistractionEntry d : distractions) {
                                            totalDistraction[0] += d.getMinutes() / 60f;
                                        }

                                        List<PieEntry> entries = new ArrayList<>();
                                        entries.add(new PieEntry(
                                                Math.max(totalStudy[0], 0.1f), "Study"));
                                        entries.add(new PieEntry(
                                                Math.max(totalDistraction[0], 0.1f), "Distraction"));

                                        PieDataSet dataSet = new PieDataSet(entries,
                                                "Study vs Distraction");
                                        dataSet.setColors(new int[]{
                                                Color.parseColor("#66BB6A"),
                                                Color.parseColor("#EF5350")
                                        });
                                        binding.chartStudyDistraction.setData(new PieData(dataSet));
                                        binding.chartStudyDistraction.invalidate();

                                        geminiHelper.generateDistractionInsight(
                                                totalStudy[0],
                                                totalDistraction[0],
                                                new GeminiHelper.GeminiCallback() {
                                                    @Override
                                                    public void onSuccess(String response) {
                                                        if (isAdded()) {
                                                            binding.tvDistractionInsight.setText(
                                                                    response.length() > 200
                                                                            ? response.substring(0, 200) + "..."
                                                                            : response);
                                                        }
                                                    }

                                                    @Override
                                                    public void onError(String error) {
                                                        if (isAdded()) {
                                                            binding.tvDistractionInsight.setText(
                                                                    R.string.no_insight);
                                                        }
                                                    }
                                                });
                                    }

                                    @Override
                                    public void onError(String error) { }
                                });
                    }

                    @Override
                    public void onError(String error) { }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (geminiHelper != null) geminiHelper.shutdown();
        binding = null;
    }
}