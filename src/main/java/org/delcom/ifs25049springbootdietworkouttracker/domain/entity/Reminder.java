package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import java.time.LocalDate;
import java.time.LocalTime;

/** Pengingat harian, misalnya minum vitamin setelah sarapan. */
public class Reminder {
    private final int id;
    private final int userId;
    private final String title;
    private final LocalTime timeOfDay;
    private boolean enabled;
    private LocalDate takenOn;

    public Reminder(int id, int userId, String title, LocalTime timeOfDay, boolean enabled, LocalDate takenOn) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.timeOfDay = timeOfDay;
        this.enabled = enabled;
        this.takenOn = takenOn;
    }

    public Reminder withId(int newId) {
        return new Reminder(newId, userId, title, timeOfDay, enabled, takenOn);
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public LocalTime getTimeOfDay() {
        return timeOfDay;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public LocalDate getTakenOn() {
        return takenOn;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void markTaken(LocalDate date) {
        this.takenOn = date;
    }

    public void clearTaken() {
        this.takenOn = null;
    }

    public boolean isTakenOn(LocalDate date) {
        return date.equals(takenOn);
    }

    /** Jatuh tempo bila aktif, waktunya sudah lewat, dan belum ditandai selesai hari ini. */
    public boolean isDue(LocalDate today, LocalTime now) {
        return enabled && !isTakenOn(today) && !now.isBefore(timeOfDay);
    }
}
