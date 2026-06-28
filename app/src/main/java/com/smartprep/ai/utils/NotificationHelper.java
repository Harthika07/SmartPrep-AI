package com.smartprep.ai.utils;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.smartprep.ai.R;
import com.smartprep.ai.receivers.ReminderReceiver;

public class NotificationHelper {
    private final Context context;
    private final NotificationManagerCompat notificationManager;

    public NotificationHelper(Context context) {
        this.context = context.getApplicationContext();
        this.notificationManager = NotificationManagerCompat.from(this.context);
        createChannels();
    }

    private void createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);

            NotificationChannel reminders = new NotificationChannel(
                    Constants.CHANNEL_REMINDERS,
                    "Study Reminders",
                    NotificationManager.IMPORTANCE_HIGH);
            reminders.setDescription("Daily study task reminders");

            NotificationChannel revision = new NotificationChannel(
                    Constants.CHANNEL_REVISION,
                    "Revision Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT);
            revision.setDescription("Spaced repetition revision alerts");

            NotificationChannel burnout = new NotificationChannel(
                    Constants.CHANNEL_BURNOUT,
                    "Burnout Alerts",
                    NotificationManager.IMPORTANCE_HIGH);
            burnout.setDescription("Burnout risk warnings");

            NotificationChannel general = new NotificationChannel(
                    Constants.CHANNEL_GENERAL,
                    "General",
                    NotificationManager.IMPORTANCE_DEFAULT);

            manager.createNotificationChannel(reminders);
            manager.createNotificationChannel(revision);
            manager.createNotificationChannel(burnout);
            manager.createNotificationChannel(general);
        }
    }

    public void showDailyReminder(String title, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, Constants.CHANNEL_REMINDERS)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);
        notificationManager.notify(Constants.NOTIFICATION_ID_DAILY, builder.build());
    }

    public void showRevisionReminder(String subject, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, Constants.CHANNEL_REVISION)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Revision: " + subject)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);
        notificationManager.notify(Constants.NOTIFICATION_ID_REVISION + subject.hashCode(), builder.build());
    }

    public void showBurnoutAlert(String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, Constants.CHANNEL_BURNOUT)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Burnout Alert")
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);
        notificationManager.notify(Constants.NOTIFICATION_ID_BURNOUT, builder.build());
    }

    public void showPomodoroComplete(String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, Constants.CHANNEL_GENERAL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Pomodoro Complete")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);
        notificationManager.notify(Constants.NOTIFICATION_ID_POMODORO, builder.build());
    }

    public void scheduleDailyReminder(int hour, int minute) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction(ReminderReceiver.ACTION_DAILY_REMINDER);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            long triggerTime = getNextTriggerTime(hour, minute);
            alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent);
        }
    }

    public void scheduleRevisionReminder(String subject, long triggerAtMillis, String message) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction(ReminderReceiver.ACTION_REVISION_REMINDER);
        intent.putExtra("subject", subject);
        intent.putExtra("message", message);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, subject.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }

    public void cancelAllReminders() {
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }

    private long getNextTriggerTime(int hour, int minute) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.HOUR_OF_DAY, hour);
        calendar.set(java.util.Calendar.MINUTE, minute);
        calendar.set(java.util.Calendar.SECOND, 0);
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1);
        }
        return calendar.getTimeInMillis();
    }
}
