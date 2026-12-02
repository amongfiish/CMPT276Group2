package ca.accessarchitects.cmpt276group2;

import androidx.room3.Dao;
import androidx.room3.Delete;
import androidx.room3.Insert;
import androidx.room3.OnConflictStrategy;
import androidx.room3.Query;

import org.jetbrains.annotations.NotNull;

@Dao
public interface MedicationDao {
    @Query("SELECT * FROM Medication WHERE name=:name")
    public Medication getByName(@NotNull String name);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public void insertMedication(Medication medication);

    @Delete
    public void deleteMedication(Medication medication);
}
