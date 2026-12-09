package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.HealthProfileRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HealthProfileUseCaseTest {
    private HealthProfileUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new HealthProfileUseCase(new HealthProfileRepository());
    }

    @Test
    void getOrCreateCreatesOnce() {
        HealthProfile first = useCase.getOrCreate(1);
        HealthProfile second = useCase.getOrCreate(1);
        assertTrue(first.getId() > 0);
        assertEquals(first.getId(), second.getId());
        assertSame(first, second);
        assertEquals(1800, first.getDailyCalorieTarget());
    }

    @Test
    void updateStoresValues() throws Exception {
        HealthProfile updated = useCase.update(1, 65, 170, 2000, 4, 12.5, 9000, DayOfWeek.SATURDAY, 200);
        assertEquals(2000, updated.getDailyCalorieTarget());
        assertEquals(DayOfWeek.SATURDAY, useCase.getOrCreate(1).getCheatDay());
        assertEquals(65.0, useCase.getOrCreate(1).getWeightKg(), 0.001);
    }

    @Test
    void updateRejectsOutOfRangeValues() {
        DayOfWeek d = DayOfWeek.SUNDAY;
        assertThrows(ValidationException.class, () -> useCase.update(1, 10, 170, 2000, 4, 10, 8000, d, 100));
        assertThrows(ValidationException.class, () -> useCase.update(1, 65, 50, 2000, 4, 10, 8000, d, 100));
        assertThrows(ValidationException.class, () -> useCase.update(1, 65, 170, 1000, 4, 10, 8000, d, 100));
        assertThrows(ValidationException.class, () -> useCase.update(1, 65, 170, 7000, 4, 10, 8000, d, 100));
        assertThrows(ValidationException.class, () -> useCase.update(1, 65, 170, 2000, 8, 10, 8000, d, 100));
        assertThrows(ValidationException.class, () -> useCase.update(1, 65, 170, 2000, 4, 600, 8000, d, 100));
        assertThrows(ValidationException.class, () -> useCase.update(1, 65, 170, 2000, 4, 10, 200000, d, 100));
        assertThrows(ValidationException.class, () -> useCase.update(1, 65, 170, 2000, 4, 10, 8000, d, 5000));
        assertThrows(ValidationException.class, () -> useCase.update(1, 65, 170, 2000, 4, 10, 8000, null, 100));
    }

    @Test
    void errorMessagesMentionTheField() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> useCase.update(1, 10, 170, 2000, 4, 10, 8000, DayOfWeek.SUNDAY, 100));
        assertTrue(ex.getMessage().contains("Berat badan"));
        ValidationException decimal = assertThrows(ValidationException.class,
                () -> useCase.update(1, 65, 170, 2000, 4, 600.5, 8000, DayOfWeek.SUNDAY, 100));
        assertTrue(decimal.getMessage().contains("500"));
    }
}
