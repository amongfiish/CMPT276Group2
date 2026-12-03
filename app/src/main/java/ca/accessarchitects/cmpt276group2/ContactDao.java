package ca.accessarchitects.cmpt276group2;

import androidx.room3.Dao;
import androidx.room3.Delete;
import androidx.room3.Insert;
import androidx.room3.OnConflictStrategy;
import androidx.room3.Query;

import org.jetbrains.annotations.NotNull;

import java.util.List;

// the different operations that can be used to access and update contacts in the database
@Dao
public interface ContactDao
{
    @Query("SELECT * FROM Contact")
    public List<Contact> getAll();

    @Query("SELECT * FROM Contact WHERE name = :name")
    public Contact getByName(@NotNull String name);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public void insertContact(Contact contact);

    @Delete
    public void deleteContact(Contact contact);
}
