package com.smartprep.ai.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.smartprep.ai.R;
import com.smartprep.ai.databinding.ActivityAddSubjectBinding;
import com.smartprep.ai.models.Subject;
import com.smartprep.ai.utils.FirestoreHelper;

public class AddSubjectActivity extends AppCompatActivity {
    private ActivityAddSubjectBinding binding;
    private FirestoreHelper firestoreHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddSubjectBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestoreHelper = FirestoreHelper.getInstance();
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.add_subject);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        String[] difficulties = {"Easy", "Medium", "Hard"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, difficulties);
        binding.spinnerDifficulty.setAdapter(adapter);

        binding.btnSaveSubject.setOnClickListener(v -> saveSubject());
    }

    private void saveSubject() {
        String name = binding.etSubjectName.getText().toString().trim();
        String examDate = binding.etExamDate.getText().toString().trim();
        String totalTopicsStr = binding.etTotalTopics.getText().toString().trim();
        String difficulty = binding.spinnerDifficulty.getSelectedItem().toString();

        if (name.isEmpty() || examDate.isEmpty() || totalTopicsStr.isEmpty()) {
            Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        int totalTopics;
        try {
            totalTopics = Integer.parseInt(totalTopicsStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.invalid_number, Toast.LENGTH_SHORT).show();
            return;
        }

        Subject subject = new Subject(name, examDate, totalTopics, difficulty, 0);
        binding.btnSaveSubject.setEnabled(false);

        firestoreHelper.saveSubject(subject, new FirestoreHelper.FirestoreCallback<String>() {
            @Override
            public void onSuccess(String result) {
                Toast.makeText(AddSubjectActivity.this, R.string.subject_saved, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String error) {
                binding.btnSaveSubject.setEnabled(true);
                Toast.makeText(AddSubjectActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
