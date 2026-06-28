package com.smartprep.ai.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.smartprep.ai.R;
import com.smartprep.ai.adapters.TaskAdapter;
import com.smartprep.ai.databinding.FragmentPlannerBinding;
import com.smartprep.ai.models.Subject;
import com.smartprep.ai.models.Task;
import com.smartprep.ai.utils.DateUtils;
import com.smartprep.ai.utils.FirestoreHelper;
import com.smartprep.ai.utils.GeminiHelper;
import java.util.ArrayList;
import java.util.List;

public class PlannerFragment extends Fragment implements TaskAdapter.TaskActionListener {
    private FragmentPlannerBinding binding;
    private FirestoreHelper firestoreHelper;
    private GeminiHelper geminiHelper;
    private TaskAdapter taskAdapter;
    private List<Task> allTasks = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPlannerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        firestoreHelper = FirestoreHelper.getInstance();
        geminiHelper = new GeminiHelper(requireContext());

        taskAdapter = new TaskAdapter(this);
        binding.rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTasks.setAdapter(taskAdapter);

        binding.btnGeneratePlan.setOnClickListener(v -> generateStudyPlan());
        binding.btnAdaptMood.setOnClickListener(v -> adaptPlanForMood());

        loadTodayTasks();
    }

    private void loadTodayTasks() {
        String today = DateUtils.today();
        binding.tvPlannerDate.setText(today);

        firestoreHelper.getTasksByDate(today, new FirestoreHelper.FirestoreListCallback<Task>() {
            @Override
            public void onSuccess(List<Task> result) {
                taskAdapter.setTasks(result);
                updateSummary(result);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateSummary(List<Task> tasks) {
        int pending = 0, completed = 0, missed = 0;
        for (Task t : tasks) {
            if (t.isPending()) pending++;
            else if (t.isCompleted()) completed++;
            else if (t.isMissed()) missed++;
        }
        binding.tvPendingCount.setText(String.valueOf(pending));
        binding.tvCompletedCount.setText(String.valueOf(completed));
        binding.tvMissedCount.setText(String.valueOf(missed));
    }

    private void generateStudyPlan() {
        binding.btnGeneratePlan.setEnabled(false);
        binding.tvPlanStatus.setText(R.string.generating_plan);

        firestoreHelper.getSubjects(new FirestoreHelper.FirestoreListCallback<Subject>() {
            @Override
            public void onSuccess(List<Subject> subjects) {
                if (subjects.isEmpty()) {
                    binding.tvPlanStatus.setText(R.string.add_subjects_first);
                    binding.btnGeneratePlan.setEnabled(true);
                    return;
                }

                geminiHelper.generateStudyPlan(subjects, 4f, 7, new GeminiHelper.GeminiCallback() {
                    @Override
                    public void onSuccess(String response) {
                        if (isAdded()) {
                            binding.tvPlanStatus.setText(response.length() > 500
                                    ? response.substring(0, 500) + "..." : response);
                            createTasksFromPlan(subjects);
                            binding.btnGeneratePlan.setEnabled(true);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        if (isAdded()) {
                            binding.tvPlanStatus.setText(error);
                            binding.btnGeneratePlan.setEnabled(true);
                        }
                    }
                });
            }

            @Override
            public void onError(String error) {
                binding.btnGeneratePlan.setEnabled(true);
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createTasksFromPlan(List<Subject> subjects) {
        String today = DateUtils.today();
        for (Subject subject : subjects) {
            Task task = new Task(
                    subject.getName(),
                    "Study " + subject.getName() + " - Topic " + (subject.getCompletedTopics() + 1),
                    today,
                    1.5f,
                    Task.STATUS_PENDING
            );
            firestoreHelper.saveTask(task, new FirestoreHelper.FirestoreCallback<String>() {
                @Override
                public void onSuccess(String result) {
                    loadTodayTasks();
                }

                @Override
                public void onError(String error) { }
            });
        }
    }

    private void adaptPlanForMood() {
        firestoreHelper.getMoodEntries(new FirestoreHelper.FirestoreListCallback<com.smartprep.ai.models.MoodEntry>() {
            @Override
            public void onSuccess(List<com.smartprep.ai.models.MoodEntry> result) {
                String mood = result.isEmpty() ? "neutral" : result.get(result.size() - 1).getMood();
                String currentPlan = binding.tvPlanStatus.getText().toString();

                geminiHelper.adaptPlanForMood(currentPlan, mood, new GeminiHelper.GeminiCallback() {
                    @Override
                    public void onSuccess(String response) {
                        if (isAdded()) {
                            binding.tvPlanStatus.setText(response);
                            rescheduleMissedTasks();
                        }
                    }

                    @Override
                    public void onError(String error) {
                        if (isAdded()) {
                            Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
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

    private void rescheduleMissedTasks() {
        firestoreHelper.getTasks(new FirestoreHelper.FirestoreListCallback<Task>() {
            @Override
            public void onSuccess(List<Task> result) {
                String tomorrow = DateUtils.tomorrow();
                for (Task task : result) {
                    if (task.isMissed()) {
                        task.setDate(tomorrow);
                        task.setStatus(Task.STATUS_PENDING);
                        firestoreHelper.saveTask(task, new FirestoreHelper.FirestoreCallback<String>() {
                            @Override
                            public void onSuccess(String r) {
                                loadTodayTasks();
                            }

                            @Override
                            public void onError(String error) { }
                        });
                    }
                }
            }

            @Override
            public void onError(String error) { }
        });
    }

    @Override
    public void onComplete(Task task) {
        firestoreHelper.updateTaskStatus(task.getId(), Task.STATUS_COMPLETED,
                new FirestoreHelper.FirestoreCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        loadTodayTasks();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onMissed(Task task) {
        firestoreHelper.updateTaskStatus(task.getId(), Task.STATUS_MISSED,
                new FirestoreHelper.FirestoreCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        loadTodayTasks();
                        adaptPlanForMood();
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
