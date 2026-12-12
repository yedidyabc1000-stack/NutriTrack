package com.yedidyabc1000.tipuach;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.Calendar;

public class ReminderReceiver extends BroadcastReceiver {
    private static final String CHANNEL = "tipuach_reminders";

    @Override public void onReceive(Context context,Intent intent) {
        long taskId=intent.getLongExtra("task_id",-1);
        AppDb db=new AppDb(context);
        AppDb.Task task=db.getTask(taskId);
        if(task==null || !task.reminder) return;
        if(db.isDue(task,AppDb.day()) && db.isReminderDue(task,AppDb.day()) && db.status(taskId,AppDb.day())==0) {
            createChannel(context);
            Intent open=new Intent(context,MainActivity.class);
            PendingIntent content=PendingIntent.getActivity(context,(int)(20000+taskId),open,PendingIntent.FLAG_UPDATE_CURRENT);
            Notification.Builder builder=new Notification.Builder(context)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("תזכורת אישית")
                .setContentText(task.title)
                .setContentIntent(content)
                .setAutoCancel(true)
                .setDefaults(Notification.DEFAULT_SOUND|Notification.DEFAULT_VIBRATE);
            if(Build.VERSION.SDK_INT>=26) builder.setChannelId(CHANNEL);
            NotificationManager manager=(NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
            manager.notify((int)(30000+taskId),builder.build());
        }
        schedule(context,task.id,task.title,task.reminderHour,task.reminderMinute);
    }

    public static void schedule(Context context,long taskId,String title,int hour,int minute) {
        AppDb db=new AppDb(context);
        AppDb.Task task=db.getTask(taskId);
        if(task==null || !task.reminder) return;
        try {
            AlarmManager alarm=(AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
            Intent intent=new Intent(context,ReminderReceiver.class);
            intent.putExtra("task_id",taskId);
            intent.putExtra("task_title",title);
            PendingIntent pi=PendingIntent.getBroadcast(context,(int)(10000+taskId),intent,PendingIntent.FLAG_UPDATE_CURRENT);

            Calendar next=Calendar.getInstance();
            next.set(Calendar.HOUR_OF_DAY,hour);
            next.set(Calendar.MINUTE,minute);
            next.set(Calendar.SECOND,0);
            next.set(Calendar.MILLISECOND,0);
            if(next.getTimeInMillis()<=System.currentTimeMillis()) next.add(Calendar.DAY_OF_YEAR,1);

            boolean found=false;
            for(int i=0;i<400;i++) {
                String date=AppDb.day(next);
                if(db.isDue(task,date) && db.isReminderDue(task,date) && db.status(taskId,date)==0) {
                    found=true;
                    break;
                }
                next.add(Calendar.DAY_OF_YEAR,1);
            }
            if(!found) return;
            if(Build.VERSION.SDK_INT>=23)
                alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.getTimeInMillis(),pi);
            else
                alarm.setExact(AlarmManager.RTC_WAKEUP,next.getTimeInMillis(),pi);
        } catch(Exception ignored) { }
    }

    private void createChannel(Context context) {
        if(Build.VERSION.SDK_INT>=26) {
            NotificationManager m=(NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
            if(m.getNotificationChannel(CHANNEL)==null) {
                NotificationChannel c=new NotificationChannel(CHANNEL,"תזכורות טיפוח",NotificationManager.IMPORTANCE_DEFAULT);
                c.setDescription("תזכורות לפעולות שהוגדרו באפליקציה");
                m.createNotificationChannel(c);
            }
        }
    }
}
