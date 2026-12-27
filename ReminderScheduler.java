package ph.purrfect.savings;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.Calendar;

public class ReminderScheduler {
    static final String PREFS = "purrfect_reminder";
    static final String HOUR = "hour";
    static final String MINUTE = "minute";
    static PendingIntent pending(Context c) {
        Intent i = new Intent(c, ReminderReceiver.class);
        return PendingIntent.getBroadcast(c, 365, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
    public static void schedule(Context c, int hour, int minute) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("enabled", true).putInt(HOUR, hour).putInt(MINUTE, minute).apply();
        AlarmManager am = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Calendar when = Calendar.getInstance();
        when.set(Calendar.HOUR_OF_DAY, hour); when.set(Calendar.MINUTE, minute); when.set(Calendar.SECOND, 0); when.set(Calendar.MILLISECOND, 0);
        if (when.getTimeInMillis() <= System.currentTimeMillis()) when.add(Calendar.DAY_OF_YEAR, 1);
        PendingIntent pi = pending(c);
        if (Build.VERSION.SDK_INT >= 31 && am.canScheduleExactAlarms()) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when.getTimeInMillis(), pi);
        } else if (Build.VERSION.SDK_INT >= 23) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when.getTimeInMillis(), pi);
        } else {
            am.set(AlarmManager.RTC_WAKEUP, when.getTimeInMillis(), pi);
        }
    }
    public static void scheduleNext(Context c) {
        android.content.SharedPreferences p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (p.getBoolean("enabled", false)) schedule(c, p.getInt(HOUR, 19), p.getInt(MINUTE, 0));
    }
    public static void cancel(Context c) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("enabled", false).apply();
        AlarmManager am = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pending(c));
    }
}
