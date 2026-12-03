package ca.accessarchitects.cmpt276group2;

import androidx.room3.ColumnTypeConverters;
import androidx.room3.Database;
import androidx.room3.RoomDatabase;

// the database that allows medications and contacts to persist across app sessions.
@Database(entities={Medication.class, Contact.class}, version=1)
@ColumnTypeConverters(Medication.MedicationConverter.class)
public abstract class MyDatabase extends RoomDatabase {
    public abstract MedicationDao medicationDao();
    public abstract ContactDao contactDao();

    public static final String NAME = "MyDatabase";
}
