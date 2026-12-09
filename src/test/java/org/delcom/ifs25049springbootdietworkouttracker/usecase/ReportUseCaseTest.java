package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.ActivityLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.HealthProfileRepository;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.MealLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.WorkoutLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ExerciseUnit;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ProgressReport;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ReportPeriod;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ScannedFoodItem;
import org.delcom.ifs25049springbootdietworkouttracker.domain.port.IFoodScanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportUseCaseTest {
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 11, 18);
    private ReportUseCase report;

    @BeforeEach
    void setUp() throws Exception {
        HealthProfileUseCase profiles = new HealthProfileUseCase(new HealthProfileRepository());
        MealLogRepository meals = new MealLogRepository();
        WorkoutLogRepository workouts = new WorkoutLogRepository();
        ActivityLogRepository activities = new ActivityLogRepository();
        report = new ReportUseCase(meals, workouts, activities, profiles);

        IFoodScanner none = new IFoodScanner() {
            @Override
            public boolean isAvailable() {
                return false;
            }

            @Override
            public List<ScannedFoodItem> scan(byte[] image, String mimeType) {
                return List.of();
            }
        };
        DietUseCase diet = new DietUseCase(meals, profiles, none);
        WorkoutUseCase workout = new WorkoutUseCase(workouts, profiles);
        ActivityUseCase activity = new ActivityUseCase(activities, profiles);

        diet.addMeal(1, LocalDate.of(2026, 11, 16), MealType.BREAKFAST, "Telur", 400, null, false);
        diet.addMeal(1, LocalDate.of(2026, 11, 17), MealType.LUNCH, "Ayam", 600, null, false);
        diet.addMeal(2, LocalDate.of(2026, 11, 17), MealType.LUNCH, "Lain", 999, null, false);
        workout.logCustom(1, LocalDate.of(2026, 11, 16), "Yoga", 20, ExerciseUnit.MINUTES);
        workout.logCustom(1, LocalDate.of(2026, 11, 17), "Yoga", 10, ExerciseUnit.MINUTES);
        activity.log(1, LocalDate.of(2026, 11, 17), ActivityType.RUNNING, 5.0, 30, 0);
    }

    @Test
    void weeklyReport() {
        ProgressReport weekly = report.build(1, ReportPeriod.WEEKLY, WEDNESDAY);

        assertEquals(3, weekly.elapsedDays());
        assertEquals(1000, weekly.caloriesIn());
        assertEquals(450, weekly.caloriesBurned());
        assertEquals(550, weekly.netCalories());
        assertEquals(5400, weekly.calorieTarget());
        assertEquals(2, weekly.workoutDays());
        assertEquals(5, weekly.workoutTarget());
        assertEquals(5.0, weekly.distanceKm(), 0.001);
        assertEquals(10.0, weekly.distanceTargetKm(), 0.001);
        assertEquals(5500, weekly.steps());
        assertEquals(24000, weekly.stepsTarget());
        assertEquals(30, weekly.activeMinutes());
        assertEquals(360, weekly.avgPaceSecondsPerKm());
        assertEquals(7, weekly.buckets().size());
        assertEquals("Sen", weekly.buckets().get(0).label());
        assertEquals(400, weekly.buckets().get(0).caloriesIn());
        assertEquals(100, weekly.buckets().get(0).caloriesBurned());
        assertEquals(350, weekly.buckets().get(1).caloriesBurned());
    }

    @Test
    void dailyReport() {
        ProgressReport daily = report.build(1, ReportPeriod.DAILY, LocalDate.of(2026, 11, 17));

        assertEquals(1, daily.elapsedDays());
        assertEquals(600, daily.caloriesIn());
        assertEquals(1, daily.workoutDays());
        assertEquals(1, daily.workoutTarget());
        assertEquals(4, daily.buckets().size());
        assertEquals("Makan Siang", daily.buckets().get(1).label());
        assertEquals(600, daily.buckets().get(1).caloriesIn());
        assertEquals(0, daily.buckets().get(0).caloriesIn());
    }

    @Test
    void monthlyReport() {
        ProgressReport monthly = report.build(1, ReportPeriod.MONTHLY, WEDNESDAY);

        assertEquals(18, monthly.elapsedDays());
        assertEquals(30, monthly.buckets().size());
        assertEquals("1", monthly.buckets().get(0).label());
        assertEquals(21, monthly.workoutTarget());
        assertEquals(1000, monthly.caloriesIn());
        assertEquals(1800 * 18, monthly.calorieTarget());
        assertEquals(42.86, monthly.distanceTargetKm(), 0.01);
    }

    @Test
    void emptyUserHasZeroPace() {
        ProgressReport empty = report.build(9, ReportPeriod.WEEKLY, WEDNESDAY);
        assertEquals(0, empty.avgPaceSecondsPerKm());
        assertEquals(0, empty.caloriesIn());
        assertEquals("Sen", ReportUseCase.shortDayName(DayOfWeek.MONDAY));
        assertEquals("Min", ReportUseCase.shortDayName(DayOfWeek.SUNDAY));
    }
}
