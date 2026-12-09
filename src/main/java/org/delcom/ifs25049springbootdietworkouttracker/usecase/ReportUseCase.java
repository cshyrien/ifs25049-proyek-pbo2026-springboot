package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.DateRange;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ProgressReport;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ReportBucket;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ReportPeriod;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IActivityLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IMealLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IWorkoutLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.service.CalorieCalculator;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Menyusun laporan progres harian, mingguan, atau bulanan. */
public class ReportUseCase {
    private static final String[] DAY_LABELS = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};

    private final IMealLogRepository meals;
    private final IWorkoutLogRepository workouts;
    private final IActivityLogRepository activities;
    private final HealthProfileUseCase profiles;

    public ReportUseCase(
            IMealLogRepository meals,
            IWorkoutLogRepository workouts,
            IActivityLogRepository activities,
            HealthProfileUseCase profiles
    ) {
        this.meals = meals;
        this.workouts = workouts;
        this.activities = activities;
        this.profiles = profiles;
    }

    /**
     * Laporan untuk periode yang memuat tanggal acuan. Target kalori dan langkah dihitung
     * sampai tanggal acuan; target latihan dan jarak dihitung untuk periode penuh.
     */
    public ProgressReport build(int userId, ReportPeriod period, LocalDate reference) {
        DateRange range = period.rangeOf(reference);
        LocalDate effectiveEnd = reference.isBefore(range.end()) ? reference : range.end();
        int elapsed = (int) ChronoUnit.DAYS.between(range.start(), effectiveEnd) + 1;
        HealthProfile profile = profiles.getOrCreate(userId);

        List<MealLog> mealLogs = meals.findByUserIdAndDateBetween(userId, range.start(), range.end());
        List<WorkoutLog> workoutLogs = workouts.findByUserIdAndDateBetween(userId, range.start(), range.end());
        List<ActivityLog> activityLogs = activities.findByUserIdAndDateBetween(userId, range.start(), range.end());

        int caloriesIn = mealLogs.stream().mapToInt(MealLog::calories).sum();
        int burned = workoutLogs.stream().mapToInt(WorkoutLog::caloriesBurned).sum()
                + activityLogs.stream().mapToInt(ActivityLog::caloriesBurned).sum();

        Set<LocalDate> workoutDays = new HashSet<>();
        workoutLogs.forEach(log -> workoutDays.add(log.date()));

        double km = activityLogs.stream().mapToDouble(ActivityLog::distanceKm).sum();
        int steps = activityLogs.stream().mapToInt(ActivityLog::steps).sum();
        int minutes = activityLogs.stream().mapToInt(ActivityLog::durationMinutes).sum();

        return new ProgressReport(
                period,
                range,
                elapsed,
                caloriesIn,
                burned,
                profile.getDailyCalorieTarget() * elapsed,
                workoutDays.size(),
                workoutTarget(period, profile, range),
                km,
                profile.getWeeklyDistanceTargetKm() * range.days() / 7.0,
                steps,
                profile.getDailyStepsTarget() * elapsed,
                minutes,
                CalorieCalculator.paceSecondsPerKm(minutes, km),
                buckets(period, range, mealLogs, workoutLogs, activityLogs)
        );
    }

    private static int workoutTarget(ReportPeriod period, HealthProfile profile, DateRange range) {
        return switch (period) {
            case DAILY -> 1;
            case WEEKLY -> profile.getWeeklyWorkoutTarget();
            case MONTHLY -> (int) Math.round(profile.getWeeklyWorkoutTarget() * range.days() / 7.0);
        };
    }

    private static List<ReportBucket> buckets(
            ReportPeriod period,
            DateRange range,
            List<MealLog> mealLogs,
            List<WorkoutLog> workoutLogs,
            List<ActivityLog> activityLogs
    ) {
        List<ReportBucket> buckets = new ArrayList<>();
        if (period == ReportPeriod.DAILY) {
            for (MealType type : MealType.values()) {
                int in = mealLogs.stream()
                        .filter(meal -> meal.mealType() == type)
                        .mapToInt(MealLog::calories)
                        .sum();
                buckets.add(new ReportBucket(type.label(), in, 0));
            }
            return buckets;
        }
        for (LocalDate day = range.start(); !day.isAfter(range.end()); day = day.plusDays(1)) {
            final LocalDate current = day;
            int in = mealLogs.stream().filter(meal -> meal.date().equals(current))
                    .mapToInt(MealLog::calories).sum();
            int out = workoutLogs.stream().filter(log -> log.date().equals(current))
                    .mapToInt(WorkoutLog::caloriesBurned).sum()
                    + activityLogs.stream().filter(log -> log.date().equals(current))
                    .mapToInt(ActivityLog::caloriesBurned).sum();
            String label = period == ReportPeriod.WEEKLY
                    ? DAY_LABELS[day.getDayOfWeek().getValue() - 1]
                    : String.valueOf(day.getDayOfMonth());
            buckets.add(new ReportBucket(label, in, out));
        }
        return buckets;
    }

    /** Nama hari pendek berbahasa Indonesia. */
    public static String shortDayName(DayOfWeek day) {
        return DAY_LABELS[day.getValue() - 1];
    }
}
