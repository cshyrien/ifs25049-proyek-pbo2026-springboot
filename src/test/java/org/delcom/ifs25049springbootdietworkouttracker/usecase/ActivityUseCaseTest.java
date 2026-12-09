package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.ActivityLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.HealthProfileRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivitySummary;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.EntityNotFoundException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActivityUseCaseTest {
    private static final LocalDate DAY = LocalDate.of(2026, 11, 17);
    private ActivityUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ActivityUseCase(new ActivityLogRepository(),
                new HealthProfileUseCase(new HealthProfileRepository()));
    }

    @Test
    void runEstimatesStepsAndUsesProfileWeight() throws Exception {
        ActivityLog log = useCase.log(1, DAY, ActivityType.RUNNING, 5.0, 30, 0);
        assertEquals(5500, log.steps());
        assertEquals(300, log.caloriesBurned());
        assertEquals(360, log.paceSecondsPerKm());
    }

    @Test
    void walkKeepsGivenSteps() throws Exception {
        ActivityLog log = useCase.log(1, DAY, ActivityType.WALKING, 3.0, 40, 4200);
        assertEquals(4200, log.steps());
        assertEquals(90, log.caloriesBurned());
    }

    @Test
    void validation() {
        assertThrows(ValidationException.class, () -> useCase.log(1, DAY, null, 5, 30, 0));
        assertThrows(ValidationException.class, () -> useCase.log(1, DAY, ActivityType.RUNNING, 0.05, 30, 0));
        assertThrows(ValidationException.class, () -> useCase.log(1, DAY, ActivityType.RUNNING, 250, 30, 0));
        assertThrows(ValidationException.class, () -> useCase.log(1, DAY, ActivityType.RUNNING, 5, 0, 0));
        assertThrows(ValidationException.class, () -> useCase.log(1, DAY, ActivityType.RUNNING, 5, 2000, 0));
        assertThrows(ValidationException.class, () -> useCase.log(1, DAY, ActivityType.RUNNING, 5, 30, 300000));
        ValidationException pace = assertThrows(ValidationException.class,
                () -> useCase.log(1, DAY, ActivityType.RUNNING, 10, 10, 0));
        assertTrue(pace.getMessage().contains("Pace"));
    }

    @Test
    void deleteChecksOwnership() throws Exception {
        ActivityLog log = useCase.log(1, DAY, ActivityType.RUNNING, 5, 30, 0);
        assertThrows(ValidationException.class, () -> useCase.delete(2, log.id()));
        assertThrows(EntityNotFoundException.class, () -> useCase.delete(1, 999));
        useCase.delete(1, log.id());
        assertTrue(useCase.logsBetween(1, DAY, DAY).isEmpty());
    }

    @Test
    void summaryTotals() throws Exception {
        useCase.log(1, DAY, ActivityType.RUNNING, 5.0, 30, 0);
        useCase.log(1, DAY.plusDays(1), ActivityType.WALKING, 3.0, 40, 4000);
        useCase.log(2, DAY, ActivityType.RUNNING, 9.0, 60, 0);

        ActivitySummary summary = useCase.summary(1, DAY, DAY.plusDays(1));
        assertEquals(8.0, summary.totalKm(), 0.001);
        assertEquals(9500, summary.totalSteps());
        assertEquals(390, summary.totalCalories());
        assertEquals(70, summary.totalMinutes());
        assertEquals(525, summary.avgPaceSecondsPerKm());

        ActivitySummary empty = useCase.summary(3, DAY, DAY);
        assertEquals(0, empty.avgPaceSecondsPerKm());
    }
}
