package org.delcom.ifs25049springbootdietworkouttracker.domain.guide;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ExerciseUnit;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutGuideItem;

import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Panduan workout mingguan bawaan aplikasi. */
public final class WorkoutGuide {
    private static final Map<DayOfWeek, List<WorkoutGuideItem>> PLAN = new EnumMap<>(DayOfWeek.class);

    static {
        PLAN.put(DayOfWeek.MONDAY, List.of(
                item(DayOfWeek.MONDAY, "Jumping jacks", 100, ExerciseUnit.REPS, 0.2),
                item(DayOfWeek.MONDAY, "Push up", 50, ExerciseUnit.REPS, 0.45),
                item(DayOfWeek.MONDAY, "Plank", 60, ExerciseUnit.SECONDS, 0.08)));
        PLAN.put(DayOfWeek.TUESDAY, List.of(
                item(DayOfWeek.TUESDAY, "Squat", 80, ExerciseUnit.REPS, 0.32),
                item(DayOfWeek.TUESDAY, "Lunges", 40, ExerciseUnit.REPS, 0.35),
                item(DayOfWeek.TUESDAY, "Mountain climbers", 60, ExerciseUnit.REPS, 0.25)));
        PLAN.put(DayOfWeek.WEDNESDAY, List.of(
                item(DayOfWeek.WEDNESDAY, "Peregangan", 15, ExerciseUnit.MINUTES, 3.0),
                item(DayOfWeek.WEDNESDAY, "Yoga ringan", 20, ExerciseUnit.MINUTES, 3.5)));
        PLAN.put(DayOfWeek.THURSDAY, List.of(
                item(DayOfWeek.THURSDAY, "Burpees", 30, ExerciseUnit.REPS, 1.0),
                item(DayOfWeek.THURSDAY, "Sit up", 50, ExerciseUnit.REPS, 0.3),
                item(DayOfWeek.THURSDAY, "Plank", 60, ExerciseUnit.SECONDS, 0.08)));
        PLAN.put(DayOfWeek.FRIDAY, List.of(
                item(DayOfWeek.FRIDAY, "Jumping jacks", 100, ExerciseUnit.REPS, 0.2),
                item(DayOfWeek.FRIDAY, "Squat", 80, ExerciseUnit.REPS, 0.32),
                item(DayOfWeek.FRIDAY, "Push up", 40, ExerciseUnit.REPS, 0.45)));
        PLAN.put(DayOfWeek.SATURDAY, List.of(
                item(DayOfWeek.SATURDAY, "High knees", 100, ExerciseUnit.REPS, 0.2),
                item(DayOfWeek.SATURDAY, "Lunges", 40, ExerciseUnit.REPS, 0.35),
                item(DayOfWeek.SATURDAY, "Plank", 90, ExerciseUnit.SECONDS, 0.08)));
        PLAN.put(DayOfWeek.SUNDAY, List.of(
                item(DayOfWeek.SUNDAY, "Peregangan", 15, ExerciseUnit.MINUTES, 3.0)));
    }

    private WorkoutGuide() {
    }

    private static WorkoutGuideItem item(DayOfWeek day, String name, int target, ExerciseUnit unit, double kcal) {
        return new WorkoutGuideItem(day, name, target, unit, kcal);
    }

    /** Daftar latihan yang dianjurkan pada hari tertentu. */
    public static List<WorkoutGuideItem> forDay(DayOfWeek day) {
        return PLAN.get(day);
    }
}
