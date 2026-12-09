package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** Data tubuh dan target milik satu pengguna. */
public class HealthProfile {
    private final int id;
    private final int userId;
    private double weightKg;
    private double heightCm;
    private int dailyCalorieTarget;
    private int weeklyWorkoutTarget;
    private double weeklyDistanceTargetKm;
    private int dailyStepsTarget;
    private DayOfWeek cheatDay;
    private int snackCalorieLimit;

    public HealthProfile(
            int id,
            int userId,
            double weightKg,
            double heightCm,
            int dailyCalorieTarget,
            int weeklyWorkoutTarget,
            double weeklyDistanceTargetKm,
            int dailyStepsTarget,
            DayOfWeek cheatDay,
            int snackCalorieLimit
    ) {
        this.id = id;
        this.userId = userId;
        this.weightKg = weightKg;
        this.heightCm = heightCm;
        this.dailyCalorieTarget = dailyCalorieTarget;
        this.weeklyWorkoutTarget = weeklyWorkoutTarget;
        this.weeklyDistanceTargetKm = weeklyDistanceTargetKm;
        this.dailyStepsTarget = dailyStepsTarget;
        this.cheatDay = cheatDay;
        this.snackCalorieLimit = snackCalorieLimit;
    }

    /** Nilai awal yang wajar untuk pengguna baru. */
    public static HealthProfile defaultFor(int userId) {
        return new HealthProfile(0, userId, 60.0, 165.0, 1800, 5, 10.0, 8000, DayOfWeek.SUNDAY, 150);
    }

    public HealthProfile withId(int newId) {
        return new HealthProfile(newId, userId, weightKg, heightCm, dailyCalorieTarget, weeklyWorkoutTarget,
                weeklyDistanceTargetKm, dailyStepsTarget, cheatDay, snackCalorieLimit);
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public double getHeightCm() {
        return heightCm;
    }

    public int getDailyCalorieTarget() {
        return dailyCalorieTarget;
    }

    public int getWeeklyWorkoutTarget() {
        return weeklyWorkoutTarget;
    }

    public double getWeeklyDistanceTargetKm() {
        return weeklyDistanceTargetKm;
    }

    public int getDailyStepsTarget() {
        return dailyStepsTarget;
    }

    public DayOfWeek getCheatDay() {
        return cheatDay;
    }

    public int getSnackCalorieLimit() {
        return snackCalorieLimit;
    }

    public boolean isCheatDay(LocalDate date) {
        return date.getDayOfWeek() == cheatDay;
    }

    /** Indeks massa tubuh (kg per meter kuadrat). */
    public double bmi() {
        double meters = heightCm / 100.0;
        return weightKg / (meters * meters);
    }

    public void update(
            double weightKg,
            double heightCm,
            int dailyCalorieTarget,
            int weeklyWorkoutTarget,
            double weeklyDistanceTargetKm,
            int dailyStepsTarget,
            DayOfWeek cheatDay,
            int snackCalorieLimit
    ) {
        this.weightKg = weightKg;
        this.heightCm = heightCm;
        this.dailyCalorieTarget = dailyCalorieTarget;
        this.weeklyWorkoutTarget = weeklyWorkoutTarget;
        this.weeklyDistanceTargetKm = weeklyDistanceTargetKm;
        this.dailyStepsTarget = dailyStepsTarget;
        this.cheatDay = cheatDay;
        this.snackCalorieLimit = snackCalorieLimit;
    }
}
