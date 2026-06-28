package com.smartprep.ai.activities;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.smartprep.ai.R;
import com.smartprep.ai.databinding.ActivityFocusBinding;
import com.smartprep.ai.models.DistractionEntry;
import com.smartprep.ai.utils.Constants;
import com.smartprep.ai.utils.DateUtils;
import com.smartprep.ai.utils.FirestoreHelper;
import com.smartprep.ai.utils.NotificationHelper;

public class FocusActivity extends AppCompatActivity {
    private ActivityFocusBinding binding;
    private CountDownTimer timer;
    private boolean isRunning = false;
    private boolean isBreak = false;
    private long timeRemaining = Constants.POMODORO_WORK_MS;
    private final FirestoreHelper firestoreHelper = FirestoreHelper.getInstance();
    private final NotificationHelper notificationHelper = new NotificationHelper(this);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFocusBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.focus_mode);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        updateTimerDisplay(timeRemaining);
        binding.progressRing.setMax(100);
        binding.progressRing.setProgress(100);

        binding.btnStartPause.setOnClickListener(v -> toggleTimer());
        binding.btnReset.setOnClickListener(v -> resetTimer());
        binding.btnLogDistraction.setOnClickListener(v -> logDistraction());
    }

    private void toggleTimer() {
        if (isRunning) {
            pauseTimer();
        } else {
            startTimer();
        }
    }

    private void startTimer() {
        isRunning = true;
        binding.btnStartPause.setText(R.string.pause);
        animateRing();

        timer = new CountDownTimer(timeRemaining, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = millisUntilFinished;
                updateTimerDisplay(millisUntilFinished);
                long total = isBreak ? Constants.POMODORO_BREAK_MS : Constants.POMODORO_WORK_MS;
                int progress = (int) ((millisUntilFinished * 100) / total);
                binding.progressRing.setProgress(progress);
            }

            @Override
            public void onFinish() {
                isRunning = false;
                onPomodoroComplete();
            }
        }.start();
    }

    private void pauseTimer() {
        isRunning = false;
        binding.btnStartPause.setText(R.string.start);
        if (timer != null) {
            timer.cancel();
        }
        binding.progressRing.clearAnimation();
    }

    private void resetTimer() {
        pauseTimer();
        isBreak = false;
        timeRemaining = Constants.POMODORO_WORK_MS;
        updateTimerDisplay(timeRemaining);
        binding.progressRing.setProgress(100);
        binding.tvSessionType.setText(R.string.work_session);
    }

    private void onPomodoroComplete() {
        if (!isBreak) {
            float hours = Constants.POMODORO_WORK_MS / (1000f * 60f * 60f);
            firestoreHelper.saveStudySession(DateUtils.today(), hours, new FirestoreHelper.FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) { }

                @Override
                public void onError(String error) { }
            });
            notificationHelper.showPomodoroComplete("Work session complete! Take a 5-minute break.");
            isBreak = true;
            timeRemaining = Constants.POMODORO_BREAK_MS;
            binding.tvSessionType.setText(R.string.break_session);
        } else {
            notificationHelper.showPomodoroComplete("Break over! Ready for another session?");
            isBreak = false;
            timeRemaining = Constants.POMODORO_WORK_MS;
            binding.tvSessionType.setText(R.string.work_session);
        }
        binding.btnStartPause.setText(R.string.start);
        updateTimerDisplay(timeRemaining);
        binding.progressRing.setProgress(100);
    }

    private void updateTimerDisplay(long millis) {
        int minutes = (int) (millis / 1000) / 60;
        int seconds = (int) (millis / 1000) % 60;
        binding.tvTimer.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void animateRing() {
        RotateAnimation rotate = new RotateAnimation(0, 360,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        rotate.setDuration(2000);
        rotate.setRepeatCount(Animation.INFINITE);
        binding.progressRing.startAnimation(rotate);
    }

    private void logDistraction() {
        String appName = binding.etDistractionApp.getText().toString().trim();
        String minutesStr = binding.etDistractionMinutes.getText().toString().trim();

        if (appName.isEmpty() || minutesStr.isEmpty()) {
            Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        int minutes;
        try {
            minutes = Integer.parseInt(minutesStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.invalid_number, Toast.LENGTH_SHORT).show();
            return;
        }

        DistractionEntry entry = new DistractionEntry(appName, minutes, DateUtils.today());
        firestoreHelper.saveDistractionEntry(entry, new FirestoreHelper.FirestoreCallback<String>() {
            @Override
            public void onSuccess(String result) {
                Toast.makeText(FocusActivity.this, R.string.distraction_logged, Toast.LENGTH_SHORT).show();
                binding.etDistractionApp.setText("");
                binding.etDistractionMinutes.setText("");
            }

            @Override
            public void onError(String error) {
                Toast.makeText(FocusActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
}
