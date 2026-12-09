package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import java.time.DayOfWeek;

/** Satu langkah dalam panduan workout harian. */
public record WorkoutGuideItem(
        DayOfWeek day,
        String exerciseName,
        int target,
        ExerciseUnit unit,
        double kcalPerUnit
) {
    /** Perkiraan kalori terbakar bila target tercapai penuh. */
    public int estimatedCalories() {
        return (int) Math.round(target * kcalPerUnit);
    }
}
