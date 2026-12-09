package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.HealthProfileRepository;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.WorkoutLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ExerciseUnit;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WeeklyWorkoutProgress;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutTask;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.EntityNotFoundException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkoutUseCaseTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 16);
    private WorkoutUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new WorkoutUseCase(new WorkoutLogRepository(),
                new HealthProfileUseCase(new HealthProfileRepository()));
    }

    @Test
    void planStartsEmptyThenMarksDone() throws Exception {
        List<WorkoutTask> plan = useCase.planFor(1, MONDAY);
        assertEquals(3, plan.size());
        assertTrue(plan.stream().noneMatch(WorkoutTask::done));

        WorkoutLog log = useCase.complete(1, MONDAY, plan.get(0).item());
        assertEquals("Jumping jacks", log.exerciseName());
        assertEquals(100, log.amount());
        assertEquals(20, log.caloriesBurned());

        List<WorkoutTask> after = useCase.planFor(1, MONDAY);
        assertTrue(after.get(0).done());
        assertEquals(log.id(), after.get(0).logId());
        assertFalse(after.get(1).done());
        assertEquals(0, after.get(1).logId());
    }

    @Test
    void completingTwiceIsRejected() throws Exception {
        WorkoutTask task = useCase.planFor(1, MONDAY).get(0);
        useCase.complete(1, MONDAY, task.item());
        assertThrows(ValidationException.class, () -> useCase.complete(1, MONDAY, task.item()));
        // pengguna lain tidak terpengaruh
        useCase.complete(2, MONDAY, task.item());
    }

    @Test
    void customWorkoutValidationAndCalories() throws Exception {
        WorkoutLog log = useCase.logCustom(1, MONDAY, " Yoga ", 20, ExerciseUnit.MINUTES);
        assertEquals("Yoga", log.exerciseName());
        assertEquals(100, log.caloriesBurned());

        assertThrows(ValidationException.class, () -> useCase.logCustom(1, MONDAY, null, 5, ExerciseUnit.REPS));
        assertThrows(ValidationException.class, () -> useCase.logCustom(1, MONDAY, "  ", 5, ExerciseUnit.REPS));
        assertThrows(ValidationException.class,
                () -> useCase.logCustom(1, MONDAY, "x".repeat(101), 5, ExerciseUnit.REPS));
        assertThrows(ValidationException.class, () -> useCase.logCustom(1, MONDAY, "A", 0, ExerciseUnit.REPS));
        assertThrows(ValidationException.class, () -> useCase.logCustom(1, MONDAY, "A", 100001, ExerciseUnit.REPS));
        assertThrows(ValidationException.class, () -> useCase.logCustom(1, MONDAY, "A", 5, null));
    }

    @Test
    void undoChecksOwnership() throws Exception {
        WorkoutLog log = useCase.logCustom(1, MONDAY, "Yoga", 10, ExerciseUnit.MINUTES);
        assertThrows(ValidationException.class, () -> useCase.undo(2, log.id()));
        assertThrows(EntityNotFoundException.class, () -> useCase.undo(1, 999));
        useCase.undo(1, log.id());
        assertTrue(useCase.logsBetween(1, MONDAY, MONDAY).isEmpty());
    }

    @Test
    void weeklyProgressCountsDistinctDays() throws Exception {
        useCase.logCustom(1, MONDAY, "A", 10, ExerciseUnit.MINUTES);
        useCase.logCustom(1, MONDAY, "B", 10, ExerciseUnit.MINUTES);
        useCase.logCustom(1, MONDAY.plusDays(2), "C", 10, ExerciseUnit.MINUTES);
        useCase.logCustom(1, MONDAY.plusDays(8), "D", 10, ExerciseUnit.MINUTES);

        WeeklyWorkoutProgress progress = useCase.weekly(1, MONDAY.plusDays(3));
        assertEquals(2, progress.daysDone());
        assertEquals(5, progress.target());
        assertEquals(150, progress.caloriesBurned());
    }
}
