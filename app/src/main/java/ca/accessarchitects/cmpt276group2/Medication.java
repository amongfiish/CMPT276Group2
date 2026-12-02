package ca.accessarchitects.cmpt276group2;

import java.time.LocalTime;
import java.util.EnumMap;
import java.util.Map;
import java.time.LocalDate;

import androidx.annotation.NonNull;
import androidx.room3.ColumnInfo;
import androidx.room3.ColumnTypeConverter;
import androidx.room3.Entity;
import androidx.room3.PrimaryKey;

import org.jetbrains.annotations.NotNull;

// stores information about a medication
@Entity
public class Medication
{
    public static class MedicationConverter
    {
        @ColumnTypeConverter
        public static String weekdaysToString(Map<Weekday, Boolean> weekdayMap)
        {
            StringBuilder weekdayString = new StringBuilder();
            for (Weekday day : Weekday.values())
            {
                boolean value = Boolean.TRUE.equals(weekdayMap.get(day));
                if (value)
                {
                    weekdayString.append("1");
                }
                else
                {
                    weekdayString.append("0");
                }
            }
            return weekdayString.toString();
        }

        @ColumnTypeConverter
        public static Map<Weekday, Boolean> stringToWeekdays(String weekdayString)
        {
            Map<Weekday, Boolean> weekdayMap = new EnumMap<>(Weekday.class);

            for (Weekday day : Weekday.values())
            {
                if (weekdayString.charAt(day.ordinal()) == '1')
                {
                    weekdayMap.replace(day, true);
                }
                else
                {
                    weekdayMap.replace(day, false);
                }
            }

            return weekdayMap;
        }

        @ColumnTypeConverter
        public static String localTimeToString(LocalTime time)
        {
            return time.toString();
        }

        @ColumnTypeConverter
        public static LocalTime stringToLocalTime(String time)
        {
            return LocalTime.parse(time);
        }
    }

    // routine replacement
    public enum Weekday
    {
        MONDAY, TUESDAY, WEDNESDAY, THURSDAY,
        FRIDAY, SATURDAY, SUNDAY, COUNT
    }

    @ColumnInfo
    Map<Weekday, Boolean> weekdays = new EnumMap<>(Weekday.class);
    @ColumnInfo
    LocalTime time;

    // misc data
    @ColumnInfo
    private int id;
    @ColumnInfo
    @PrimaryKey
    @NotNull
    private String name;
    @ColumnInfo
    private String dosage;

    @ColumnInfo
    private String lastTakenDate = "";

    // TODO image of medication

    public Medication(String name, String dosage)
    {
        this.id = Math.abs((name + dosage + System.nanoTime()).hashCode());
        this.name = name;
        this.dosage = dosage;
        this.time = LocalTime.MIDNIGHT;

        for (Weekday weekday : Weekday.values())
        {
            this.weekdays.put(weekday, false);
        }
    }

    public int getId()
    {
        return id;
    }

    public void setId(int id)
    {
        this.id = id;
    }

    public boolean hasAnyWeekdaySelected()
    {
        for (Weekday weekday : Weekday.values())
        {
            if (weekday != Weekday.COUNT && Boolean.TRUE.equals(weekdays.get(weekday)))
            {
                return true;
            }
        }
        return false;
    }

    public boolean getWeekday(Weekday weekday)
    {
        return Boolean.TRUE.equals(weekdays.get(weekday));
    }

    public void setWeekday(Weekday weekday)
    {
        try
        {
            weekdays.replace(weekday, true);
        }
        catch (Exception e)
        {
            // TODO: some form of error handling
            return;
        }
    }

    public void unsetWeekday(Weekday weekday)
    {
        try
        {
            weekdays.replace(weekday, false);
        }
        catch (Exception e)
        {
            // TODO
            return;
        }
    }

    public LocalTime getTime()
    {
        return time;
    }

    public void setTime(LocalTime time)
    {
        this.time = time;
    }

    // getters/setters
    public @NotNull String getName()
    {
        return name;
    }

    public String getDosage() {
        return dosage;
    }

    public void setName(@NotNull String name)
    {
        this.name = name;
    }

    public void setDosage(String dosage)
    {
        this.dosage = dosage;
    }

    public boolean isTakenToday()
    {
        return lastTakenDate.equals(LocalDate.now().toString());
    }

    public void markTakenToday()
    {
        lastTakenDate = LocalDate.now().toString();
    }

    public void markNotTaken()
    {
        lastTakenDate = "";
    }

    public String getLastTakenDate()
    {
        return lastTakenDate;
    }

    public void setLastTakenDate(String lastTakenDate)
    {
        this.lastTakenDate = lastTakenDate;
    }

    // TODO: addRoutine() and related for release 2 :)
}
