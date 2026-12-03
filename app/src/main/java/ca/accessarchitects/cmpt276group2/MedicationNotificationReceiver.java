package ca.accessarchitects.cmpt276group2;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

// Responsible for displaying system notification, rescheduling next occurrence
// and sending email notification to the contact(s).
// If the dose was already marked as taken today, no notification or email is sent.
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

        String name = (rawName != null && !rawName.trim().isEmpty())
                ? rawName.trim()
                : context.getString(R.string.notif_default_name);
        String dosage = intent.getStringExtra(NotificationHelper.EXTRA_MEDICATION_DOSAGE);

        int calendarDay = intent.getIntExtra(NotificationHelper.EXTRA_DAY_OF_WEEK, -1);

        boolean isDaily = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_DAILY, false);

        // always schedule the next occurrence (next week or next day), taken or not
        NotificationHelper.rescheduleNextOccurrence(context, medicationId, name, dosage, calendarDay, isDaily);

        // the user already pressed Taken for today, so there is nothing to remind anyone about
        Medication med = findMedicationById(medicationId);
        if (med != null && med.isTakenToday())
        {
            return;
        }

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

    // looks the medication up by id, or returns null if it isn't in memory
    private Medication findMedicationById(int medicationId)
    {
        DataHandler data = DataHandler.getInstance();
        for (int i = 0; i < data.getMedicationCount(); i++)
        {
            Medication med = data.getMedication(i);
            if (med != null && med.getId() == medicationId)
            {
                return med;
            }
        }
        return null;
    }
}