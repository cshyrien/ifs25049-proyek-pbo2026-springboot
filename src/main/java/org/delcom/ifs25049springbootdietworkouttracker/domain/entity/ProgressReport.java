package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import java.util.List;

/** Ringkasan progres pengguna pada satu periode. */
public record ProgressReport(
        ReportPeriod period,
        DateRange range,
        int elapsedDays,
        int caloriesIn,
        int caloriesBurned,
        int calorieTarget,
        int workoutDays,
        int workoutTarget,
        double distanceKm,
        double distanceTargetKm,
        int steps,
        int stepsTarget,
        int activeMinutes,
        int avgPaceSecondsPerKm,
        List<ReportBucket> buckets
) {
    /** Kalori bersih: kalori masuk dikurangi kalori terbakar. */
    public int netCalories() {
        return caloriesIn - caloriesBurned;
    }
}
