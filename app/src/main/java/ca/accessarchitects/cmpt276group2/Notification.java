package ca.accessarchitects.cmpt276group2;

import android.content.Context;
import java.time.LocalDateTime;

// manages information about notifications to send to the user and their contacts.
public class Notification
{
    private int id;
    private int medicationId;
    private String title;
    private String message;
    private LocalDateTime triggerTime;
    private boolean cleared;

    public Notification(String title, String message)
    {
        this.id = (int) (System.currentTimeMillis() & 0x7FFFFFFF);
        this.title = title;
        this.message = message;
        this.cleared = false;
        this.triggerTime = LocalDateTime.now();
    }

    public Notification(int medicationId, String title, String message, LocalDateTime triggerTime)
    {
        this.id = (int) (System.currentTimeMillis() & 0x7FFFFFFF);
        this.medicationId = medicationId;
        this.title = title;
        this.message = message;
        this.triggerTime = triggerTime;
        this.cleared = false;
    }

    public void trigger(Context context)
    {
        NotificationHelper.showNotification(context, id, title, message);
    }

    public static void trigger(Context context, int notificationId, String title, String message)
    {
        NotificationHelper.showNotification(context, notificationId, title, message);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMedicationId() { return medicationId; }
    public void setMedicationId(int medicationId) { this.medicationId = medicationId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getTriggerTime() { return triggerTime; }
    public void setTriggerTime(LocalDateTime triggerTime) { this.triggerTime = triggerTime; }

    public boolean isCleared() { return cleared; }
    public void setCleared(boolean cleared) { this.cleared = cleared; }
}
