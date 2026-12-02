package ca.accessarchitects.cmpt276group2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.RecyclerView;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;

// functionally identical to ContactAdapter. check there for relevant comments.
public class MedicationAdapter extends RecyclerView.Adapter<MedicationAdapter.MedicationViewHolder>
{
    private OnMedicationClickListener listener;

    public interface OnMedicationClickListener
    {
        void onMedicationClick(int position);
    }

    public MedicationAdapter(OnMedicationClickListener listener)
    {
        this.listener = listener;
    }

    @NonNull
    @Override
    public MedicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View view = LayoutInflater.from(parent.getContext()).inflate(
                R.layout.item_medication, parent, false);
        return new MedicationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicationViewHolder holder, int position)
    {
        Medication medication = DataHandler.getInstance().getMedication(position);
        if (medication == null) {
            return;
        }

        holder.nameView.setText(medication.getName());
        holder.dosageView.setText(medication.getDosage());

        StringBuilder days = new StringBuilder();
        for (Medication.Weekday weekday : Medication.Weekday.values())
        {
            if (weekday == Medication.Weekday.COUNT || !medication.getWeekday(weekday))
            {
                continue;
            }
            if (days.length() > 0)
            {
                days.append(", ");
            }
            days.append(DayOfWeek.valueOf(weekday.name())
                    .getDisplayName(TextStyle.SHORT, Locale.getDefault()));
        }

        String timeText = days.length() == 0
                ? medication.getTime().toString()
                : medication.getTime() + " (" + days + ")";
        holder.timeView.setText(timeText);
        // TODO: holder.imageView.setImageBitmap(..);

        holder.editView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onMedicationClick(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return DataHandler.getInstance().getMedicationCount();
    }

    static class MedicationViewHolder extends RecyclerView.ViewHolder
    {
        final TextView nameView;
        final TextView dosageView;
        final TextView timeView;
        // TODO: final ImageView imageView;
        final ImageButton editView;

        MedicationViewHolder(@NonNull View itemView)
        {
            super(itemView);
            nameView = itemView.findViewById(R.id.medicationName);
            dosageView = itemView.findViewById(R.id.medicationDosage);
            timeView = itemView.findViewById(R.id.medicationTime);
            // TODO: imageView = itemView.findViewById(R.id.medicationImage);
            editView = itemView.findViewById(R.id.editMedicationButton);
        }
    }
}
