package com.smartprep.ai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.smartprep.ai.R;
import com.smartprep.ai.models.Subject;
import java.util.ArrayList;
import java.util.List;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder> {
    public interface SubjectClickListener {
        void onSubjectClick(Subject subject);
    }

    private List<Subject> subjects = new ArrayList<>();
    private final SubjectClickListener listener;

    public SubjectAdapter(SubjectClickListener listener) {
        this.listener = listener;
    }

    public void setSubjects(List<Subject> subjects) {
        this.subjects = subjects != null ? subjects : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject, parent, false);
        return new SubjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectViewHolder holder, int position) {
        holder.bind(subjects.get(position));
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    class SubjectViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvExamDate;
        private final TextView tvDifficulty;
        private final TextView tvProgress;
        private final ProgressBar progressBar;

        SubjectViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvSubjectName);
            tvExamDate = itemView.findViewById(R.id.tvExamDate);
            tvDifficulty = itemView.findViewById(R.id.tvDifficulty);
            tvProgress = itemView.findViewById(R.id.tvProgress);
            progressBar = itemView.findViewById(R.id.progressBar);
        }

        void bind(Subject subject) {
            tvName.setText(subject.getName());
            tvExamDate.setText(itemView.getContext().getString(R.string.exam_date_format, subject.getExamDate()));
            tvDifficulty.setText(subject.getDifficulty());
            int pct = (int) subject.getCompletionPercentage();
            tvProgress.setText(itemView.getContext().getString(R.string.progress_format, pct));
            progressBar.setProgress(pct);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onSubjectClick(subject);
            });
        }
    }
}
