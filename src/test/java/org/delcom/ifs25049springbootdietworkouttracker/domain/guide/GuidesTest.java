package org.delcom.ifs25049springbootdietworkouttracker.domain.guide;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ExerciseUnit;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealRule;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutGuideItem;
import org.delcom.ifs25049springbootdietworkouttracker.domain.service.CalorieCalculator;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuidesTest {

    @Test
    void everyDayHasWorkoutGuide() {
        for (DayOfWeek day : DayOfWeek.values()) {
            List<WorkoutGuideItem> items = WorkoutGuide.forDay(day);
            assertFalse(items.isEmpty());
            for (WorkoutGuideItem item : items) {
                assertEquals(day, item.day());
                assertTrue(item.target() > 0);
            }
        }
        assertEquals("Jumping jacks", WorkoutGuide.forDay(DayOfWeek.MONDAY).get(0).exerciseName());
        assertEquals(100, WorkoutGuide.forDay(DayOfWeek.MONDAY).get(0).target());
    }

    @Test
    void cleanEatingHasThreeMealsPerDay() {
        for (DayOfWeek day : DayOfWeek.values()) {
            List<MealRule> rules = CleanEatingGuide.forDay(day, DayOfWeek.SUNDAY);
            assertEquals(3, rules.size());
            assertEquals(MealType.BREAKFAST, rules.get(0).mealType());
            assertEquals(MealType.LUNCH, rules.get(1).mealType());
            assertEquals(MealType.DINNER, rules.get(2).mealType());
        }
    }

    @Test
    void cheatDayIsFreeAndOtherDaysAreNot() {
        List<MealRule> sunday = CleanEatingGuide.forDay(DayOfWeek.SUNDAY, DayOfWeek.SUNDAY);
        assertTrue(sunday.stream().allMatch(MealRule::free));

        List<MealRule> monday = CleanEatingGuide.forDay(DayOfWeek.MONDAY, DayOfWeek.SUNDAY);
        assertTrue(monday.stream().noneMatch(MealRule::free));
        assertTrue(monday.get(0).requirement().contains("telur"));

        List<MealRule> sundayNormal = CleanEatingGuide.forDay(DayOfWeek.SUNDAY, DayOfWeek.SATURDAY);
        assertTrue(sundayNormal.stream().noneMatch(MealRule::free));
    }

    @Test
    void snackGuide() {
        assertFalse(SnackGuide.allowed().isEmpty());
        assertFalse(SnackGuide.avoid().isEmpty());
        assertTrue(SnackGuide.isAllowed("apel"));
        assertTrue(SnackGuide.isAllowed("Almond 10 butir"));
        assertTrue(SnackGuide.isAllowed("Yogurt plain tanpa gula rasa original"));
        assertFalse(SnackGuide.isAllowed("Keripik pedas"));
    }

    @Test
    void calorieCalculator() {
        assertEquals(300, CalorieCalculator.activityCalories(ActivityType.RUNNING, 60, 5));
        assertEquals(150, CalorieCalculator.activityCalories(ActivityType.WALKING, 60, 5));
        assertEquals(5500, CalorieCalculator.estimateSteps(ActivityType.RUNNING, 5));
        assertEquals(330, CalorieCalculator.paceSecondsPerKm(33, 6));
        assertEquals(0, CalorieCalculator.paceSecondsPerKm(33, 0));
        assertEquals(23, CalorieCalculator.exerciseCalories(50, 0.45));
        assertEquals(0.3, CalorieCalculator.defaultKcalPerUnit(ExerciseUnit.REPS), 0.001);
        assertEquals(0.08, CalorieCalculator.defaultKcalPerUnit(ExerciseUnit.SECONDS), 0.001);
        assertEquals(5.0, CalorieCalculator.defaultKcalPerUnit(ExerciseUnit.MINUTES), 0.001);
    }
}
