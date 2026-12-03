package ca.accessarchitects.cmpt276group2;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.Calendar;

// Manages notification channel creation, scheduling, and displaying system notifications for
// medication reminders
public class NotificationHelper
{
    public static final String CHANNEL_ID = "medication_reminders_channel";
    public static final String CHANNEL_NAME = "Medication Reminders";
    public static final String CHANNEL_DESC = "Notifications for scheduled medication times";

    public static final String EXTRA_MEDICATION_ID = "extra_medication_id";
    public static final String EXTRA_MEDICATION_NAME = "extra_medication_name";
    public static final String EXTRA_MEDICATION_DOSAGE = "extra_medication_dosage";
    public static final String EXTRA_DAY_OF_WEEK = "extra_day_of_week";
    public static final String EXTRA_IS_DAILY = "extra_is_daily";

    // Creates notification channel
    public static void createNotificationChannel(Context context)
    {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
        );
        channel.setDescription(CHANNEL_DESC);
        channel.enableVibration(true);
        channel.enableLights(true);

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null)
        {
            manager.createNotificationChannel(channel);
        }
    }

    // Schedules an alarm for a medication for its scheduled day(s)
    public static void scheduleMedicationAlarms(Context context, Medication medication)
    {
        if (medication == null || medication.getTime() == null)
        {
            return;
        }

        cancelMedicationAlarms(context, medication);

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null)
        {
            return;
        }

        int hour = medication.getTime().getHour();
        int minute = medication.getTime().getMinute();

        if (medication.hasAnyWeekdaySelected())
        {
            for (Medication.Weekday weekday : Medication.Weekday.values())
            {
                if (weekday == Medication.Weekday.COUNT || !medication.getWeekday(weekday))
                {
                    continue;
                }

                int calendarDay = toCalendarDay(weekday);
                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.HOUR_OF_DAY, hour);
                cal.set(Calendar.MINUTE, minute);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                cal.set(Calendar.DAY_OF_WEEK, calendarDay);

                if (cal.getTimeInMillis() <= System.currentTimeMillis())
                {
                    cal.add(Calendar.DAY_OF_YEAR, 7);
                }

                int requestCode = getRequestCode(medication.getId(), weekday.ordinal());
                Intent intent = new Intent(context, MedicationNotificationReceiver.class);
                intent.putExtra(EXTRA_MEDICATION_ID, medication.getId());
                intent.putExtra(EXTRA_MEDICATION_NAME, medication.getName());
                intent.putExtra(EXTRA_MEDICATION_DOSAGE, medication.getDosage());
                intent.putExtra(EXTRA_DAY_OF_WEEK, calendarDay);
                intent.putExtra(EXTRA_IS_DAILY, false);

                PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        context,
                        requestCode,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );

                scheduleAlarm(alarmManager, cal.getTimeInMillis(), pendingIntent);
            }
        }
        else
        {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, minute);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);

            if (cal.getTimeInMillis() <= System.currentTimeMillis())
            {
                cal.add(Calendar.DAY_OF_YEAR, 1);
            }

            int requestCode = getRequestCode(medication.getId(), 9);
            Intent intent = new Intent(context, MedicationNotificationReceiver.class);
            intent.putExtra(EXTRA_MEDICATION_ID, medication.getId());
            intent.putExtra(EXTRA_MEDICATION_NAME, medication.getName());
            intent.putExtra(EXTRA_MEDICATION_DOSAGE, medication.getDosage());
            intent.putExtra(EXTRA_DAY_OF_WEEK, -1);
            intent.putExtra(EXTRA_IS_DAILY, true);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            scheduleAlarm(alarmManager, cal.getTimeInMillis(), pendingIntent);
        }
    }

    // Helper method to schedule alarms
    private static void scheduleAlarm(AlarmManager alarmManager, long triggerAtMillis, PendingIntent pendingIntent)
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        {
            if (alarmManager.canScheduleExactAlarms())
            {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            }
            else
            {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            }
        }
        else
        {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }

    // Cancels current alarms for the associated medication
    public static void cancelMedicationAlarms(Context context, Medication medication)
    {
        if (medication == null)
        {
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null)
        {
            return;
        }

        for (Medication.Weekday weekday : Medication.Weekday.values())
        {
            int requestCode = getRequestCode(medication.getId(), weekday.ordinal());
            Intent intent = new Intent(context, MedicationNotificationReceiver.class);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
            );
            if (pendingIntent != null)
            {
                alarmManager.cancel(pendingIntent);
                pendingIntent.cancel();
            }
        }

        int dailyRequestCode = getRequestCode(medication.getId(), 9);
        Intent intent = new Intent(context, MedicationNotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                dailyRequestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );
        if (pendingIntent != null)
        {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    // Reschedules the next alarm for a medication after it triggers
    public static void rescheduleNextOccurrence(Context context, int medicationId, String name, String dosage, int calendarDay, boolean isDaily)
    {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null)
        {
            return;
        }

        Calendar cal = Calendar.getInstance();
        if (isDaily)
        {
            cal.add(Calendar.DAY_OF_YEAR, 1);
            int requestCode = getRequestCode(medicationId, 9);
            Intent intent = new Intent(context, MedicationNotificationReceiver.class);
            intent.putExtra(EXTRA_MEDICATION_ID, medicationId);
            intent.putExtra(EXTRA_MEDICATION_NAME, name);
            intent.putExtra(EXTRA_MEDICATION_DOSAGE, dosage);
            intent.putExtra(EXTRA_DAY_OF_WEEK, -1);
            intent.putExtra(EXTRA_IS_DAILY, true);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            scheduleAlarm(alarmManager, cal.getTimeInMillis(), pendingIntent);
        }
        else
        {
            cal.add(Calendar.DAY_OF_YEAR, 7);
            Medication.Weekday weekday = fromCalendarDay(calendarDay);
            int requestCode = getRequestCode(medicationId, weekday.ordinal());
            Intent intent = new Intent(context, MedicationNotificationReceiver.class);
            intent.putExtra(EXTRA_MEDICATION_ID, medicationId);
            intent.putExtra(EXTRA_MEDICATION_NAME, name);
            intent.putExtra(EXTRA_MEDICATION_DOSAGE, dosage);
            intent.putExtra(EXTRA_DAY_OF_WEEK, calendarDay);
            intent.putExtra(EXTRA_IS_DAILY, false);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            scheduleAlarm(alarmManager, cal.getTimeInMillis(), pendingIntent);
        }
    }

    // Displays system notification to user
    public static void showNotification(Context context, int notificationId, String title, String message)
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        {
            if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            {
                return;
            }
        }

        createNotificationChannel(context);

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_medication_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(pendingIntent);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        try
        {
            notificationManager.notify(notificationId, builder.build());
        }
        catch (SecurityException ignored)
        {
        }
    }

    // Cancels an active notification
    public static void cancelNotification(Context context, int notificationId)
    {
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.cancel(notificationId);
    }

    // Creates a unique request code
    public static int getRequestCode(int medicationId, int subId)
    {
        return (medicationId * 10) + (subId % 10);
    }

    // Converts Medication.Weekday enum to a Calendar day int
    public static int toCalendarDay(Medication.Weekday weekday)
    {
        switch (weekday)
        {
            case MONDAY: return Calendar.MONDAY;
            case TUESDAY: return Calendar.TUESDAY;
            case WEDNESDAY: return Calendar.WEDNESDAY;
            case THURSDAY: return Calendar.THURSDAY;
            case FRIDAY: return Calendar.FRIDAY;
            case SATURDAY: return Calendar.SATURDAY;
            default: return Calendar.SUNDAY;
        }
    }

    // Turns a Calendar day int to a Medication.Weekday enum
    public static Medication.Weekday fromCalendarDay(int calendarDay)
    {
        switch (calendarDay)
        {
            case Calendar.MONDAY: return Medication.Weekday.MONDAY;
            case Calendar.TUESDAY: return Medication.Weekday.TUESDAY;
            case Calendar.WEDNESDAY: return Medication.Weekday.WEDNESDAY;
            case Calendar.THURSDAY: return Medication.Weekday.THURSDAY;
            case Calendar.FRIDAY: return Medication.Weekday.FRIDAY;
            case Calendar.SATURDAY: return Medication.Weekday.SATURDAY;
            default: return Medication.Weekday.SUNDAY;
        }
    }
}