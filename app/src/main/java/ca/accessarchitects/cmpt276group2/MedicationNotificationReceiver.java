package ca.accessarchitects.cmpt276group2;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class MedicationNotificationReceiver extends BroadcastReceiver
{
    @Override
    public void onReceive(Context context, Intent intent)
    {
        if (intent == null)
        {
            return;
        }

        int medicationId = intent.getIntExtra(NotificationHelper.EXTRA_MEDICATION_ID, -1);
        String rawName = intent.getStringExtra(NotificationHelper.EXTRA_MEDICATION_NAME);
        String name = (rawName != null && !rawName.trim().isEmpty())
                ? rawName.trim()
                : context.getString(R.string.notif_default_name);
        String dosage = intent.getStringExtra(NotificationHelper.EXTRA_MEDICATION_DOSAGE);
        int calendarDay = intent.getIntExtra(NotificationHelper.EXTRA_DAY_OF_WEEK, -1);
        boolean isDaily = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_DAILY, false);

        String title = context.getString(R.string.notif_title, name);
        String message;
        if (dosage != null && !dosage.trim().isEmpty())
        {
            message = context.getString(R.string.notif_message_with_dosage, dosage.trim(), name);
        }
        else
        {
            message = context.getString(R.string.notif_message_no_dosage, name);
        }

        int notificationId = (medicationId != -1) ? medicationId : (int) System.currentTimeMillis();

        NotificationHelper.showNotification(context, notificationId, title, message);

        // Reschedule next occurrence (next week or next day)
        NotificationHelper.rescheduleNextOccurrence(context, medicationId, name, dosage, calendarDay, isDaily);
    }
}