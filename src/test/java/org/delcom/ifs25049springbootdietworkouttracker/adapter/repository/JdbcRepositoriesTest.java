package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ExerciseUnit;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.Reminder;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.Role;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.User;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutLog;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcRepositoriesTest {
    private static final LocalDate DAY = LocalDate.of(2026, 11, 16);

    private SqlExecutor sql;
    private JdbcUserRepository users;
    private int userId;

    @BeforeEach
    void setUp() {
        DataSource dataSource = createDataSource();
        SchemaInitializer.initialize(dataSource);
        SchemaInitializer.initialize(dataSource);
        sql = new SqlExecutor(dataSource);
        users = new JdbcUserRepository(dataSource);
        userId = users.saveNew("andi", "hash", "Andi", Role.USER).getId();
    }

    private DataSource createDataSource() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:dw_repo_" + System.nanoTime() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        dataSource.setUser("sa");
        dataSource.setPassword("");
        return dataSource;
    }

    @Test
    void userCrudAndFinders() {
        assertTrue(userId > 0);
        assertTrue(users.findByUsername("ANDI").isPresent());
        assertEquals(1, users.findAll().size());
        assertTrue(users.findById(userId).isPresent());
        assertEquals(1, users.findBy(user -> user.getUsername().equals("andi")).size());

        User saved = users.findById(userId).orElseThrow();
        saved.changeFullName("Andi Baru");
        saved.changePhotoPath("profiles/a.png");
        users.update(saved);
        assertEquals("Andi Baru", users.findById(userId).orElseThrow().getFullName());

        User viaSave = users.save(new User(0, "budi", "h", "Budi", Role.USER, null));
        assertTrue(viaSave.getId() > 0);
        assertTrue(users.deleteById(viaSave.getId()));
        assertFalse(users.deleteById(viaSave.getId()));
        assertTrue(users.findByUsername("tidakada").isEmpty());
        assertTrue(users.findById(999).isEmpty());
    }

    @Test
    void healthProfileCrud() {
        JdbcHealthProfileRepository repository = new JdbcHealthProfileRepository(sql);
        assertTrue(repository.findByUserId(userId).isEmpty());

        HealthProfile saved = repository.save(HealthProfile.defaultFor(userId));
        assertTrue(saved.getId() > 0);
        HealthProfile loaded = repository.findByUserId(userId).orElseThrow();
        assertEquals(1800, loaded.getDailyCalorieTarget());
        assertEquals(DayOfWeek.SUNDAY, loaded.getCheatDay());
        assertEquals(60.0, loaded.getWeightKg(), 0.001);

        loaded.update(70.5, 172, 2100, 4, 12.5, 9000, DayOfWeek.SATURDAY, 200);
        repository.update(loaded);
        HealthProfile changed = repository.findById(saved.getId()).orElseThrow();
        assertEquals(70.5, changed.getWeightKg(), 0.001);
        assertEquals(DayOfWeek.SATURDAY, changed.getCheatDay());
        assertEquals(1, repository.findAll().size());
        assertEquals(1, repository.findBy(profile -> profile.getUserId() == userId).size());
        assertTrue(repository.deleteById(saved.getId()));
    }

    @Test
    void workoutLogCrud() {
        JdbcWorkoutLogRepository repository = new JdbcWorkoutLogRepository(sql);
        WorkoutLog saved = repository.save(new WorkoutLog(0, userId, DAY, "Push up", 50, ExerciseUnit.REPS, 23));
        repository.save(new WorkoutLog(0, userId, DAY.plusDays(10), "Plank", 60, ExerciseUnit.SECONDS, 5));

        assertEquals(1, repository.findByUserIdAndDateBetween(userId, DAY, DAY.plusDays(1)).size());
        assertEquals(2, repository.findByUserIdAndDateBetween(userId, DAY, DAY.plusDays(10)).size());
        WorkoutLog loaded = repository.findById(saved.id()).orElseThrow();
        assertEquals(ExerciseUnit.REPS, loaded.unit());
        assertEquals(DAY, loaded.date());

        repository.update(new WorkoutLog(saved.id(), userId, DAY, "Push up", 60, ExerciseUnit.REPS, 27));
        assertEquals(60, repository.findById(saved.id()).orElseThrow().amount());
        assertTrue(repository.deleteById(saved.id()));
        assertFalse(repository.deleteById(saved.id()));
    }

    @Test
    void activityLogCrud() {
        JdbcActivityLogRepository repository = new JdbcActivityLogRepository(sql);
        ActivityLog saved = repository.save(new ActivityLog(0, userId, ActivityType.RUNNING, DAY, 5.2, 30, 5700, 312));

        ActivityLog loaded = repository.findByUserIdAndDateBetween(userId, DAY, DAY).get(0);
        assertEquals(ActivityType.RUNNING, loaded.type());
        assertEquals(5.2, loaded.distanceKm(), 0.001);
        assertEquals(5700, loaded.steps());

        repository.update(new ActivityLog(saved.id(), userId, ActivityType.WALKING, DAY, 3.0, 40, 4000, 90));
        assertEquals(ActivityType.WALKING, repository.findById(saved.id()).orElseThrow().type());
        assertTrue(repository.findByUserIdAndDateBetween(userId, DAY.plusDays(1), DAY.plusDays(2)).isEmpty());
        assertTrue(repository.deleteById(saved.id()));
    }

    @Test
    void mealLogCrud() {
        JdbcMealLogRepository repository = new JdbcMealLogRepository(sql);
        MealLog saved = repository.save(new MealLog(0, userId, DAY, MealType.BREAKFAST, "Telur rebus", 155, "meals/a.jpg", true));
        repository.save(new MealLog(0, userId, DAY, MealType.SNACK, "Apel", 95, null, false));

        assertEquals(2, repository.findByUserIdAndDateBetween(userId, DAY, DAY).size());
        MealLog loaded = repository.findById(saved.id()).orElseThrow();
        assertTrue(loaded.scanned());
        assertEquals("meals/a.jpg", loaded.photoPath());
        assertNull(repository.findByUserIdAndDateBetween(userId, DAY, DAY).get(1).photoPath());

        repository.update(new MealLog(saved.id(), userId, DAY, MealType.LUNCH, "Telur dadar", 200, null, false));
        assertEquals("Telur dadar", repository.findById(saved.id()).orElseThrow().foodName());
        assertEquals(MealType.LUNCH, repository.findById(saved.id()).orElseThrow().mealType());
        assertTrue(repository.deleteById(saved.id()));
    }

    @Test
    void reminderCrud() {
        JdbcReminderRepository repository = new JdbcReminderRepository(sql);
        Reminder saved = repository.save(new Reminder(0, userId, "Vitamin", LocalTime.of(8, 0), true, null));
        repository.save(new Reminder(0, userId, "Air", LocalTime.of(7, 0), true, DAY));

        assertEquals(2, repository.findByUserId(userId).size());
        assertEquals("Air", repository.findByUserId(userId).get(0).getTitle());
        assertEquals(DAY, repository.findByUserId(userId).get(0).getTakenOn());
        Reminder loaded = repository.findById(saved.getId()).orElseThrow();
        assertNull(loaded.getTakenOn());
        assertEquals(LocalTime.of(8, 0), loaded.getTimeOfDay());

        loaded.markTaken(DAY);
        loaded.setEnabled(false);
        repository.update(loaded);
        Reminder changed = repository.findById(saved.getId()).orElseThrow();
        assertEquals(DAY, changed.getTakenOn());
        assertFalse(changed.isEnabled());

        changed.clearTaken();
        repository.update(changed);
        assertNull(repository.findById(saved.getId()).orElseThrow().getTakenOn());
        assertTrue(repository.deleteById(saved.getId()));
    }
}
