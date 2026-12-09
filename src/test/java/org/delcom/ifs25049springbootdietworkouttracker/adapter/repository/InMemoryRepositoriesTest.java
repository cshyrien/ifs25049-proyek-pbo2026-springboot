package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ExerciseUnit;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.Reminder;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutLog;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryRepositoriesTest {
    private static final LocalDate DAY = LocalDate.of(2026, 11, 16);

    @Test
    void healthProfileRepository() {
        HealthProfileRepository repository = new HealthProfileRepository();
        HealthProfile saved = repository.save(HealthProfile.defaultFor(4));
        assertEquals(1, saved.getId());
        assertTrue(repository.findByUserId(4).isPresent());
        assertTrue(repository.findByUserId(5).isEmpty());
        assertEquals(1, repository.findAll().size());
        assertTrue(repository.findById(1).isPresent());
        assertEquals(1, repository.findBy(profile -> profile.getUserId() == 4).size());
    }

    @Test
    void workoutLogRepositoryFiltersByUserAndDate() {
        WorkoutLogRepository repository = new WorkoutLogRepository();
        repository.save(new WorkoutLog(0, 1, DAY, "A", 1, ExerciseUnit.REPS, 1));
        repository.save(new WorkoutLog(0, 1, DAY.plusDays(5), "B", 1, ExerciseUnit.REPS, 1));
        repository.save(new WorkoutLog(0, 2, DAY, "C", 1, ExerciseUnit.REPS, 1));

        assertEquals(1, repository.findByUserIdAndDateBetween(1, DAY, DAY.plusDays(1)).size());
        assertEquals(2, repository.findByUserIdAndDateBetween(1, DAY, DAY.plusDays(5)).size());
        assertTrue(repository.findByUserIdAndDateBetween(1, DAY.minusDays(3), DAY.minusDays(1)).isEmpty());
        assertTrue(repository.findByUserIdAndDateBetween(1, DAY.plusDays(6), DAY.plusDays(9)).isEmpty());
    }

    @Test
    void activityAndMealRepositories() {
        ActivityLogRepository activities = new ActivityLogRepository();
        activities.save(new ActivityLog(0, 1, ActivityType.RUNNING, DAY, 5, 30, 5000, 300));
        assertEquals(1, activities.findByUserIdAndDateBetween(1, DAY, DAY).size());
        assertTrue(activities.findByUserIdAndDateBetween(2, DAY, DAY).isEmpty());

        MealLogRepository meals = new MealLogRepository();
        meals.save(new MealLog(0, 1, DAY, MealType.LUNCH, "Nasi", 300, null, false));
        assertEquals(1, meals.findByUserIdAndDateBetween(1, DAY, DAY).size());
        assertTrue(meals.findByUserIdAndDateBetween(1, DAY.plusDays(1), DAY.plusDays(2)).isEmpty());
    }

    @Test
    void updateReplacesByIdAndDeleteRemoves() {
        MealLogRepository meals = new MealLogRepository();
        MealLog saved = meals.save(new MealLog(0, 1, DAY, MealType.LUNCH, "Nasi", 300, null, false));
        meals.update(new MealLog(saved.id(), 1, DAY, MealType.LUNCH, "Nasi uduk", 350, null, false));
        meals.update(new MealLog(999, 1, DAY, MealType.LUNCH, "Hantu", 1, null, false));

        assertEquals("Nasi uduk", meals.findById(saved.id()).orElseThrow().foodName());
        assertEquals(1, meals.findAll().size());
        assertTrue(meals.deleteById(saved.id()));
        assertFalse(meals.deleteById(saved.id()));
    }

    @Test
    void reminderRepository() {
        ReminderRepository repository = new ReminderRepository();
        repository.save(new Reminder(0, 1, "A", LocalTime.NOON, true, null));
        repository.save(new Reminder(0, 2, "B", LocalTime.NOON, true, null));
        assertEquals(1, repository.findByUserId(1).size());
        assertTrue(repository.findByUserId(3).isEmpty());
    }
}
