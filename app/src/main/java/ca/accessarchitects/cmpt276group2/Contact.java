package ca.accessarchitects.cmpt276group2;

import androidx.annotation.NonNull;
import androidx.room3.ColumnInfo;
import androidx.room3.Entity;
import androidx.room3.PrimaryKey;

import org.jetbrains.annotations.NotNull;

// skeleton of the Contact class to be used with notifications
@Entity
public class Contact
{
    @ColumnInfo
    @PrimaryKey
    @NotNull
    private String name = "";
    @ColumnInfo
    private String email;
    @ColumnInfo
    private String phoneNumber;

    // constructor
    public Contact(String name, String email, String phoneNumber)
    {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    // getters and setters
    public @NotNull String getName() { return name; }
    public void setName(@NotNull String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}
