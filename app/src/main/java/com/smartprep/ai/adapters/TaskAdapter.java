package com.smartprep.ai.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.smartprep.ai.R;
import com.smartprep.ai.models.Task;
import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    public interface TaskActionListener {
        void onComplete(Task task);
        void onMissed(Task task);
    }

    private List<Task> tasks = new ArrayList<>();
    private final TaskActionListener listener;

    public TaskAdapter(TaskActionListener listener) {
        this.listener = listener;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks != null ? tasks : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(tasks.get(position));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvSubject;
        private final TextView tvTopic;
        private final TextView tvHours;
        private final TextView tvStatus;
        private final MaterialButton btnComplete;
        private final MaterialButton btnMissed;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvTopic = itemView.findViewById(R.id.tvTopic);
            tvHours = itemView.findViewById(R.id.tvHours);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnComplete = itemView.findViewById(R.id.btnComplete);
            btnMissed = itemView.findViewById(R.id.btnMissed);
        }

        void bind(Task task) {
            tvSubject.setText(task.getSubjectName());
            tvTopic.setText(task.getTopic());
            tvHours.setText(itemView.getContext().getString(R.string.hours_format, task.getEstimatedHours()));
            tvStatus.setText(task.getStatus());

            int statusColor;
            if (task.isCompleted()) {
                statusColor = Color.parseColor("#66BB6A");
                btnComplete.setEnabled(false);
                btnMissed.setEnabled(false);
            } else if (task.isMissed()) {
                statusColor = Color.parseColor("#EF5350");
                btnComplete.setEnabled(false);
                btnMissed.setEnabled(false);
            } else {
                statusColor = Color.parseColor("#FFA726");
                btnComplete.setEnabled(true);
                btnMissed.setEnabled(true);
            }
            tvStatus.setTextColor(statusColor);

            btnComplete.setOnClickListener(v -> {
                if (listener != null) listener.onComplete(task);
            });
            btnMissed.setOnClickListener(v -> {
                if (listener != null) listener.onMissed(task);
            });
        }
    }
}
