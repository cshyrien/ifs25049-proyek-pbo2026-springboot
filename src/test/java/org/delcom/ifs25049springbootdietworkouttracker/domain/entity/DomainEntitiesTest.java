package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainEntitiesTest {

    @Test
    void healthProfileDefaultsAndBmi() {
        HealthProfile profile = HealthProfile.defaultFor(7);
        assertEquals(7, profile.getUserId());
        assertEquals(0, profile.getId());
        assertEquals(1800, profile.getDailyCalorieTarget());
        assertEquals(DayOfWeek.SUNDAY, profile.getCheatDay());
        assertEquals(22.0, profile.bmi(), 0.1);
        assertTrue(profile.isCheatDay(LocalDate.of(2026, 11, 22)));
        assertFalse(profile.isCheatDay(LocalDate.of(2026, 11, 23)));
    }

    @Test
    void healthProfileUpdateAndWithId() {
        HealthProfile profile = HealthProfile.defaultFor(1);
        profile.update(70, 170, 2000, 4, 12.5, 9000, DayOfWeek.SATURDAY, 200);
        HealthProfile saved = profile.withId(9);

        assertEquals(9, saved.getId());
        assertEquals(70.0, saved.getWeightKg(), 0.001);
        assertEquals(170.0, saved.getHeightCm(), 0.001);
        assertEquals(2000, saved.getDailyCalorieTarget());
        assertEquals(4, saved.getWeeklyWorkoutTarget());
        assertEquals(12.5, saved.getWeeklyDistanceTargetKm(), 0.001);
        assertEquals(9000, saved.getDailyStepsTarget());
        assertEquals(DayOfWeek.SATURDAY, saved.getCheatDay());
        assertEquals(200, saved.getSnackCalorieLimit());
    }

    @Test
    void reminderDueLogic() {
        Reminder reminder = new Reminder(1, 2, "Vitamin", LocalTime.of(8, 0), true, null);
        LocalDate today = LocalDate.of(2026, 11, 16);

        assertEquals(1, reminder.getId());
        assertEquals(2, reminder.getUserId());
        assertEquals("Vitamin", reminder.getTitle());
        assertEquals(LocalTime.of(8, 0), reminder.getTimeOfDay());
        assertFalse(reminder.isDue(today, LocalTime.of(7, 59)));
        assertTrue(reminder.isDue(today, LocalTime.of(8, 0)));

        reminder.markTaken(today);
        assertTrue(reminder.isTakenOn(today));
        assertFalse(reminder.isDue(today, LocalTime.of(9, 0)));
        assertTrue(reminder.isDue(today.plusDays(1), LocalTime.of(9, 0)));

        reminder.clearTaken();
        assertNull(reminder.getTakenOn());
        reminder.setEnabled(false);
        assertFalse(reminder.isEnabled());
        assertFalse(reminder.isDue(today, LocalTime.of(9, 0)));
        assertEquals(5, reminder.withId(5).getId());
    }

    @Test
    void recordsExposeDerivedValues() {
        WorkoutGuideItem item = new WorkoutGuideItem(DayOfWeek.MONDAY, "Push up", 50, ExerciseUnit.REPS, 0.45);
        assertEquals(23, item.estimatedCalories());
        assertEquals("x", ExerciseUnit.REPS.suffix());

        ActivityLog log = new ActivityLog(0, 1, ActivityType.RUNNING, LocalDate.of(2026, 11, 16), 5.0, 30, 5500, 300);
        assertEquals(360, log.paceSecondsPerKm());
        assertEquals(4, log.withId(4).id());

        assertEquals(3, new WorkoutLog(0, 1, LocalDate.now(), "A", 1, ExerciseUnit.REPS, 1).withId(3).id());
        assertEquals(6, new MealLog(0, 1, LocalDate.now(), MealType.LUNCH, "Nasi", 200, null, false).withId(6).id());
        assertEquals("Sarapan", MealType.BREAKFAST.label());
        assertEquals("Lari", ActivityType.RUNNING.label());
        assertEquals(1.0, ActivityType.RUNNING.kcalPerKgPerKm(), 0.001);
        assertEquals(1300, ActivityType.WALKING.stepsPerKm());
    }

    @Test
    void dateRangeAndPeriods() {
        LocalDate wednesday = LocalDate.of(2026, 11, 18);

        DateRange week = ReportPeriod.WEEKLY.rangeOf(wednesday);
        assertEquals(LocalDate.of(2026, 11, 16), week.start());
        assertEquals(LocalDate.of(2026, 11, 22), week.end());
        assertEquals(7, week.days());
        assertTrue(week.contains(wednesday));
        assertFalse(week.contains(LocalDate.of(2026, 11, 23)));
        assertFalse(week.contains(LocalDate.of(2026, 11, 15)));

        DateRange month = ReportPeriod.MONTHLY.rangeOf(wednesday);
        assertEquals(30, month.days());
        assertEquals(1, ReportPeriod.DAILY.rangeOf(wednesday).days());
        assertEquals("Mingguan", ReportPeriod.WEEKLY.label());
    }

    @Test
    void progressReportNetCalories() {
        ProgressReport report = new ProgressReport(ReportPeriod.DAILY, new DateRange(LocalDate.now(), LocalDate.now()),
                1, 1500, 400, 1800, 1, 1, 5.0, 1.4, 6000, 8000, 30, 360, java.util.List.of());
        assertEquals(1100, report.netCalories());
        assertEquals(MealType.SNACK, MealType.valueOf("SNACK"));
        assertEquals("Camilan", MealType.SNACK.label());
    }
}
