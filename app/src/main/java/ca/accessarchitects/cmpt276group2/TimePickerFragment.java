package ca.accessarchitects.cmpt276group2;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.TimePicker;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import java.time.LocalTime;
import java.util.Calendar;

public class TimePickerFragment extends DialogFragment
    implements TimePickerDialog.OnTimeSetListener
{
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState)
    {
        final Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        if (getActivity() instanceof MedicationActivity)
        {
            MedicationActivity activity = (MedicationActivity) getActivity();
            LocalTime existingTime = activity.getMedicationTime();
            if (existingTime != null)
            {
                hour = existingTime.getHour();
                minute = existingTime.getMinute();
            }
        }

        return new TimePickerDialog(getActivity(), this, hour, minute,
                DateFormat.is24HourFormat(getActivity()));
    }

    @Override
    public void onTimeSet(TimePicker view, int hourOfDay, int minute)
    {
        if (getActivity() instanceof MedicationActivity)
        {
            MedicationActivity activity = (MedicationActivity) getActivity();
            activity.processSelectedTime(hourOfDay, minute);
        }
    }
}
