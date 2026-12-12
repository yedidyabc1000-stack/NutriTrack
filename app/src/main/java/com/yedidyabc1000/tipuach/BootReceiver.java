package com.yedidyabc1000.tipuach;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context,Intent intent) {
        if(intent==null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        AppDb db=new AppDb(context);
        for(AppDb.Task task:db.getReminderTasks()) {
            ReminderReceiver.schedule(context,task.id,task.title,task.reminderHour,task.reminderMinute);
        }
    }
}
