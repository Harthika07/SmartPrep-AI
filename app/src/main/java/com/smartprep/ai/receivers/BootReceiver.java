package com.smartprep.ai.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.smartprep.ai.utils.NotificationHelper;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            NotificationHelper helper = new NotificationHelper(context);
            helper.scheduleDailyReminder(8, 0);
        }
    }
}
