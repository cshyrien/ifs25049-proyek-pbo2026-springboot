package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import java.time.LocalDate;

/** Catatan satu sesi lari atau jalan. */
public record ActivityLog(
        int id,
        int userId,
        ActivityType type,
        LocalDate date,
        double distanceKm,
        int durationMinutes,
        int steps,
        int caloriesBurned
) {
    public ActivityLog withId(int newId) {
        return new ActivityLog(newId, userId, type, date, distanceKm, durationMinutes, steps, caloriesBurned);
    }

    /** Pace dalam detik per kilometer. */
    public int paceSecondsPerKm() {
        return (int) Math.round(durationMinutes * 60.0 / distanceKm);
    }
}
