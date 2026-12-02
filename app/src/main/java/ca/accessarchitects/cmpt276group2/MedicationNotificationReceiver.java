package ca.accessarchitects.cmpt276group2;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

// Responsible for displaying system notification, rescheduling next occurrence
// and sending email notification to the contact(s)
public class MedicationNotificationReceiver extends BroadcastReceiver
{
    // Gets medication reminder broadcast, shows the notification, schedules the next occurrence,
    // and triggers the sending of the email to contact(s)
    @Override
    public void onReceive(Context context, Intent intent)
    {
        if (intent == null)
        {
            return;
        }

        int medicationId = intent.getIntExtra(NotificationHelper.EXTRA_MEDICATION_ID, -1);

        String rawName = intent.getStringExtra(NotificationHelper.EXTRA_MEDICATION_NAME);

        String name = (rawName != null && !rawName.trim().isEmpty()) ? rawName.trim() : "Medication";

        String dosage = intent.getStringExtra(NotificationHelper.EXTRA_MEDICATION_DOSAGE);

        int calendarDay = intent.getIntExtra(NotificationHelper.EXTRA_DAY_OF_WEEK, -1);

        boolean isDaily = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_DAILY, false);

        String title = "Medication Reminder: " + name;
        String message;
        if (dosage != null && !dosage.trim().isEmpty())
        {
            message = "Time to take your " + dosage + " of " + name + ".";
        }
        else
        {
            message = "Time to take your " + name + ".";
        }

        int notificationId = (medicationId != -1) ? medicationId : (int) System.currentTimeMillis();

        NotificationHelper.showNotification(context, notificationId, title, message);

        // Reschedule next occurrence (next week or next day)
        NotificationHelper.rescheduleNextOccurrence(context, medicationId, name, dosage, calendarDay, isDaily);

        // Send email notification to contacts if any exist
        if (EmailSender.hasContactEmails(context))
        {
            final PendingResult pendingResult = goAsync();
            EmailSender.sendBackgroundEmailAsync(
                    context,
                    name,
                    dosage,
                    (success, resultMessage) -> pendingResult.finish()
            );
        }
    }
}