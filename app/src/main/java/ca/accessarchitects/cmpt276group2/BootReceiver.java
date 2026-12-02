package ca.accessarchitects.cmpt276group2;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver
{
    @Override
    public void onReceive(Context context, Intent intent)
    {
        if (intent != null && Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()))
        {
            NotificationHelper.createNotificationChannel(context);
            DataHandler handler = DataHandler.getInstance();
            for (int i = 0; i < handler.getMedicationCount(); i++)
            {
                Medication med = handler.getMedication(i);
                if (med != null)
                {
                    NotificationHelper.scheduleMedicationAlarms(context, med);
                }
            }
        }
    }
}
