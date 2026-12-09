package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import java.time.LocalDate;

/** Catatan satu latihan yang sudah dikerjakan. */
public record WorkoutLog(
        int id,
        int userId,
        LocalDate date,
        String exerciseName,
        int amount,
        ExerciseUnit unit,
        int caloriesBurned
) {
    public WorkoutLog withId(int newId) {
        return new WorkoutLog(newId, userId, date, exerciseName, amount, unit, caloriesBurned);
    }
}
