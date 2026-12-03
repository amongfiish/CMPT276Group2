package ca.accessarchitects.cmpt276group2;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.time.LocalTime;

public class MedicationActivity extends AppCompatActivity
{

    private MedicationAdapter adapter;
    private TextView emptyText;
    private LocalTime medicationTime = LocalTime.MIDNIGHT;
    private TextView dialogTimeText;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_medications);

        emptyText = findViewById(R.id.emptyText);
        RecyclerView recyclerView = findViewById(R.id.medicationsRecyclerView);
        FloatingActionButton addButton = findViewById(R.id.addMedicationButton);

        adapter = new MedicationAdapter(this::showMedicationDialog);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        addButton.setOnClickListener(v -> showMedicationDialog(-1));

        updateEmptyState();
    }

    private void showMedicationDialog(int position)
    {
        boolean isEdit = position >= 0;
        Medication existing = isEdit ? DataHandler.getInstance().getMedication(position) : null;

        medicationTime = LocalTime.MIDNIGHT;

        View form = LayoutInflater.from(this).inflate(R.layout.add_medication, null);
        TextInputEditText inputName = form.findViewById(R.id.inputName);
        TextInputEditText inputDosage = form.findViewById(R.id.inputDosage);
        TextView inputTime = form.findViewById(R.id.timeText);
        dialogTimeText = inputTime;

        ToggleButton toggleMonday = form.findViewById(R.id.toggleMonday);
        ToggleButton toggleTuesday = form.findViewById(R.id.toggleTuesday);
        ToggleButton toggleWednesday = form.findViewById(R.id.toggleWednesday);
        ToggleButton toggleThursday = form.findViewById(R.id.toggleThursday);
        ToggleButton toggleFriday = form.findViewById(R.id.toggleFriday);
        ToggleButton toggleSaturday = form.findViewById(R.id.toggleSaturday);
        ToggleButton toggleSunday = form.findViewById(R.id.toggleSunday);

        Button setTimeButton = form.findViewById(R.id.buttonSetTime);
        setTimeButton.setOnClickListener(v -> new TimePickerFragment().show(getSupportFragmentManager(), "timePicker"));

        if (isEdit && existing != null)
        {
            medicationTime = existing.getTime();

            inputName.setText(existing.getName());
            inputDosage.setText(existing.getDosage());

            toggleMonday.setChecked(existing.getWeekday(Medication.Weekday.MONDAY));
            toggleTuesday.setChecked(existing.getWeekday(Medication.Weekday.TUESDAY));
            toggleWednesday.setChecked(existing.getWeekday(Medication.Weekday.WEDNESDAY));
            toggleThursday.setChecked(existing.getWeekday(Medication.Weekday.THURSDAY));
            toggleFriday.setChecked(existing.getWeekday(Medication.Weekday.FRIDAY));
            toggleSaturday.setChecked(existing.getWeekday(Medication.Weekday.SATURDAY));
            toggleSunday.setChecked(existing.getWeekday(Medication.Weekday.SUNDAY));
        }

        inputTime.setText(medicationTime.toString());

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(isEdit ? R.string.med_dialog_edit_title : R.string.med_dialog_add_title)
                .setView(form)
                .setPositiveButton(R.string.action_save, null)
                .setNegativeButton(R.string.action_cancel, null);

        if (isEdit && existing != null)
        {
            builder.setNeutralButton(R.string.action_delete, (d, which) -> {
                NotificationHelper.cancelMedicationAlarms(this, existing);
                DataHandler.getInstance().removeMedication(position);
                adapter.notifyItemRemoved(position);
                updateEmptyState();
            });
        }

        AlertDialog dialogCreateMedication = builder.create();

        dialogCreateMedication.setOnShowListener(d ->
                dialogCreateMedication.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    String name = inputName.getText() != null ? inputName.getText().toString().trim() : "";
                    String dosage = inputDosage.getText() != null ? inputDosage.getText().toString().trim() : "";

                    if (TextUtils.isEmpty(name)) {
                        inputName.setError(getString(R.string.contacts_error_name_required));
                        return;
                    }

                    if (isEdit && existing != null) {
                        existing.setName(name);
                        existing.setDosage(dosage);
                        existing.setTime(medicationTime);

                        setOrUnsetWeekday(existing, Medication.Weekday.MONDAY, toggleMonday.isChecked());
                        setOrUnsetWeekday(existing, Medication.Weekday.TUESDAY, toggleTuesday.isChecked());
                        setOrUnsetWeekday(existing, Medication.Weekday.WEDNESDAY, toggleWednesday.isChecked());
                        setOrUnsetWeekday(existing, Medication.Weekday.THURSDAY, toggleThursday.isChecked());
                        setOrUnsetWeekday(existing, Medication.Weekday.FRIDAY, toggleFriday.isChecked());
                        setOrUnsetWeekday(existing, Medication.Weekday.SATURDAY, toggleSaturday.isChecked());
                        setOrUnsetWeekday(existing, Medication.Weekday.SUNDAY, toggleSunday.isChecked());

                        NotificationHelper.scheduleMedicationAlarms(this, existing);
                        DataHandler.getInstance().replaceMedication(position, existing);
                        adapter.notifyItemChanged(position);
                    } else {
                        Medication newMed = new Medication(name, dosage);
                        newMed.setTime(medicationTime);

                        setOrUnsetWeekday(newMed, Medication.Weekday.MONDAY, toggleMonday.isChecked());
                        setOrUnsetWeekday(newMed, Medication.Weekday.TUESDAY, toggleTuesday.isChecked());
                        setOrUnsetWeekday(newMed, Medication.Weekday.WEDNESDAY, toggleWednesday.isChecked());
                        setOrUnsetWeekday(newMed, Medication.Weekday.THURSDAY, toggleThursday.isChecked());
                        setOrUnsetWeekday(newMed, Medication.Weekday.FRIDAY, toggleFriday.isChecked());
                        setOrUnsetWeekday(newMed, Medication.Weekday.SATURDAY, toggleSaturday.isChecked());
                        setOrUnsetWeekday(newMed, Medication.Weekday.SUNDAY, toggleSunday.isChecked());

                        int newPosition = DataHandler.getInstance().addMedication(newMed);
                        NotificationHelper.scheduleMedicationAlarms(this, newMed);
                        adapter.notifyItemInserted(newPosition);
                    }
                    updateEmptyState();
                    dialogCreateMedication.dismiss();
                }));

        dialogCreateMedication.show();
    }

    private void setOrUnsetWeekday(Medication med, Medication.Weekday weekday, boolean isChecked)
    {
        if (isChecked) {
            med.setWeekday(weekday);
        } else {
            med.unsetWeekday(weekday);
        }
    }

    public void processSelectedTime(int hour, int minute)
    {
        medicationTime = LocalTime.of(hour, minute);
        if (dialogTimeText != null)
        {
            dialogTimeText.setText(medicationTime.toString());
        }
    }

    public LocalTime getMedicationTime()
    {
        return medicationTime;
    }

    private void updateEmptyState()
    {
        emptyText.setVisibility(DataHandler.getInstance().getMedicationCount() == 0 ? View.VISIBLE : View.GONE);
    }
}
