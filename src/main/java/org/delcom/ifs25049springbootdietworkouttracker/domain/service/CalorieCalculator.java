package org.delcom.ifs25049springbootdietworkouttracker.domain.service;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ExerciseUnit;

/** Rumus perkiraan kalori, langkah, dan pace. Seluruhnya logika murni tanpa efek samping. */
public final class CalorieCalculator {

    private CalorieCalculator() {
    }

    /** Kalori terbakar saat lari atau jalan, berdasarkan berat badan dan jarak. */
    public static int activityCalories(ActivityType type, double weightKg, double distanceKm) {
        return (int) Math.round(type.kcalPerKgPerKm() * weightKg * distanceKm);
    }

    /** Perkiraan langkah bila pengguna tidak mengisinya. */
    public static int estimateSteps(ActivityType type, double distanceKm) {
        return (int) Math.round(type.stepsPerKm() * distanceKm);
    }

    /** Pace dalam detik per kilometer; 0 bila jarak tidak valid. */
    public static int paceSecondsPerKm(double totalMinutes, double distanceKm) {
        if (distanceKm <= 0) {
            return 0;
        }
        return (int) Math.round(totalMinutes * 60.0 / distanceKm);
    }

    /** Kalori latihan dari jumlah repetisi/durasi dan kalori per satuan. */
    public static int exerciseCalories(int amount, double kcalPerUnit) {
        return (int) Math.round(amount * kcalPerUnit);
    }

    /** Kalori per satuan bawaan untuk latihan di luar panduan. */
    public static double defaultKcalPerUnit(ExerciseUnit unit) {
        return switch (unit) {
            case REPS -> 0.3;
            case SECONDS -> 0.08;
            case MINUTES -> 5.0;
        };
    }
}
