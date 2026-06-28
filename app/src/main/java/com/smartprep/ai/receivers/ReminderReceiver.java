package com.smartprep.ai.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.smartprep.ai.utils.NotificationHelper;

public class ReminderReceiver extends BroadcastReceiver {
    public static final String ACTION_DAILY_REMINDER = "com.smartprep.ai.DAILY_REMINDER";
    public static final String ACTION_REVISION_REMINDER = "com.smartprep.ai.REVISION_REMINDER";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;

        NotificationHelper helper = new NotificationHelper(context);
        switch (intent.getAction()) {
            case ACTION_DAILY_REMINDER:
                helper.showDailyReminder("Time to Study!", "Check your planner for today's tasks.");
                break;
            case ACTION_REVISION_REMINDER:
                String subject = intent.getStringExtra("subject");
                String message = intent.getStringExtra("message");
                helper.showRevisionReminder(
                        subject != null ? subject : "Subject",
                        message != null ? message : "Time to revise!");
                break;
        }
    }
}
