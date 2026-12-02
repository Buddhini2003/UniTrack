package com.example.unitrack;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.util.Calendar;

public class ReminderHelper {

    public static void schedule(Context ctx, Task t) {
        cancel(ctx, t.id);
        if (t.reminder == 0 || t.done == 1) return;

        Calendar c = DateUtil.parse(t.dueDate);
        c.set(Calendar.HOUR_OF_DAY, 8);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        if (t.reminder == 2) {
            c.add(Calendar.DAY_OF_YEAR, -1);
        } else if (t.reminder == 3) {
            c = Calendar.getInstance();
            c.add(Calendar.MINUTE, 1);
        }
        if (c.getTimeInMillis() <= System.currentTimeMillis()) return;

        Intent i = new Intent(ctx, ReminderReceiver.class);
        i.putExtra("id", t.id);
        i.putExtra("title", t.title);
        i.putExtra("subject", t.subject);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, t.id, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, c.getTimeInMillis(), pi);
    }

    public static void cancel(Context ctx, int id) {
        Intent i = new Intent(ctx, ReminderReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, id, i,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pi != null) {
            AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            am.cancel(pi);
            pi.cancel();
        }
    }
}