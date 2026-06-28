package com.smartprep.ai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.smartprep.ai.R;
import com.smartprep.ai.models.VivaQuestion;
import java.util.ArrayList;
import java.util.List;

public class VivaAdapter extends RecyclerView.Adapter<VivaAdapter.VivaViewHolder> {
    public interface VivaActionListener {
        void onShowHint(VivaQuestion question);
        void onMarkPracticed(VivaQuestion question);
    }

    private List<VivaQuestion> questions = new ArrayList<>();
    private final VivaActionListener listener;

    public VivaAdapter(VivaActionListener listener) {
        this.listener = listener;
    }

    public void setQuestions(List<VivaQuestion> questions) {
        this.questions = questions != null ? questions : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VivaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_viva, parent, false);
        return new VivaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VivaViewHolder holder, int position) {
        holder.bind(questions.get(position));
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    class VivaViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvQuestion;
        private final TextView tvSubject;
        private final TextView tvStatus;
        private final MaterialButton btnHint;
        private final MaterialButton btnPracticed;

        VivaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestion = itemView.findViewById(R.id.tvQuestion);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnHint = itemView.findViewById(R.id.btnHint);
            btnPracticed = itemView.findViewById(R.id.btnPracticed);
        }

        void bind(VivaQuestion question) {
            tvQuestion.setText(question.getQuestion());
            tvSubject.setText(question.getSubject());
            tvStatus.setText(question.getStatus());

            btnHint.setOnClickListener(v -> {
                if (listener != null) listener.onShowHint(question);
            });
            btnPracticed.setOnClickListener(v -> {
                if (listener != null) listener.onMarkPracticed(question);
            });
        }
    }
}
