package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.HealthProfileRepository;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.MealLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.DailyDiet;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealResult;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealRule;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ScannedFoodItem;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.EntityNotFoundException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ScanException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.port.IFoodScanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DietUseCaseTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 16);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 11, 22);

    private boolean scannerOn;
    private HealthProfileUseCase profiles;
    private DietUseCase useCase;

    @BeforeEach
    void setUp() {
        scannerOn = true;
        profiles = new HealthProfileUseCase(new HealthProfileRepository());
        IFoodScanner scanner = new IFoodScanner() {
            @Override
            public boolean isAvailable() {
                return scannerOn;
            }

            @Override
            public List<ScannedFoodItem> scan(byte[] image, String mimeType) throws ScanException {
                if (!scannerOn) {
                    throw new ScanException("mati");
                }
                return List.of(new ScannedFoodItem("Telur rebus", 155, "2 butir"),
                        new ScannedFoodItem("Bayam", 40, "1 mangkuk"));
            }
        };
        useCase = new DietUseCase(new MealLogRepository(), profiles, scanner);
    }

    @Test
    void breakfastFromTwoScannedItemsAndRemainingCalories() throws Exception {
        for (ScannedFoodItem item : useCase.scan(new byte[] {1, 2, 3}, "image/jpeg")) {
            useCase.addMeal(1, MONDAY, MealType.BREAKFAST, item.name(), item.calories(), "meals/a.jpg", true);
        }
        DailyDiet diet = useCase.summary(1, MONDAY);
        assertEquals(195, diet.consumed());
        assertEquals(1800, diet.target());
        assertEquals(1605, diet.remaining());
        assertEquals(195, (int) diet.byMeal().get(MealType.BREAKFAST));
        assertEquals(0, (int) diet.byMeal().get(MealType.DINNER));
        assertFalse(diet.cheatDay());
    }

    @Test
    void remainingGoesNegativeWhenOverTarget() throws Exception {
        useCase.addMeal(1, MONDAY, MealType.DINNER, "Pesta", 2000, null, false);
        assertEquals(-200, useCase.summary(1, MONDAY).remaining());
    }

    @Test
    void snackWarnings() throws Exception {
        MealResult ok = useCase.addMeal(1, MONDAY, MealType.SNACK, "Apel", 95, null, false);
        assertTrue(ok.warnings().isEmpty());

        MealResult bad = useCase.addMeal(1, MONDAY, MealType.SNACK, "Keripik", 200, null, false);
        assertEquals(2, bad.warnings().size());

        MealResult overOnly = useCase.addMeal(1, MONDAY, MealType.SNACK, "Telur rebus", 78, null, false);
        assertEquals(1, overOnly.warnings().size());
        assertTrue(overOnly.warnings().get(0).contains("melebihi"));
    }

    @Test
    void cheatDayHasNoSnackWarnings() throws Exception {
        MealResult result = useCase.addMeal(1, SUNDAY, MealType.SNACK, "Keripik", 900, null, false);
        assertTrue(result.warnings().isEmpty());
        assertTrue(useCase.summary(1, SUNDAY).cheatDay());
    }

    @Test
    void nonSnackMealsNeverWarn() throws Exception {
        assertTrue(useCase.addMeal(1, MONDAY, MealType.LUNCH, "Nasi goreng", 700, null, false).warnings().isEmpty());
    }

    @Test
    void validation() {
        assertThrows(ValidationException.class, () -> useCase.addMeal(1, MONDAY, null, "A", 10, null, false));
        assertThrows(ValidationException.class, () -> useCase.addMeal(1, MONDAY, MealType.LUNCH, null, 10, null, false));
        assertThrows(ValidationException.class, () -> useCase.addMeal(1, MONDAY, MealType.LUNCH, " ", 10, null, false));
        assertThrows(ValidationException.class,
                () -> useCase.addMeal(1, MONDAY, MealType.LUNCH, "x".repeat(151), 10, null, false));
        assertThrows(ValidationException.class, () -> useCase.addMeal(1, MONDAY, MealType.LUNCH, "A", 0, null, false));
        assertThrows(ValidationException.class, () -> useCase.addMeal(1, MONDAY, MealType.LUNCH, "A", 6000, null, false));
    }

    @Test
    void deleteChecksOwnership() throws Exception {
        MealResult result = useCase.addMeal(1, MONDAY, MealType.LUNCH, "Nasi", 300, null, false);
        int id = result.meal().id();
        assertThrows(ValidationException.class, () -> useCase.delete(2, id));
        assertThrows(EntityNotFoundException.class, () -> useCase.delete(1, 999));
        useCase.delete(1, id);
        assertTrue(useCase.mealsOn(1, MONDAY).isEmpty());
    }

    @Test
    void guideFollowsCheatDay() throws Exception {
        List<MealRule> monday = useCase.guideFor(1, MONDAY);
        assertTrue(monday.stream().noneMatch(MealRule::free));
        assertTrue(useCase.guideFor(1, SUNDAY).stream().allMatch(MealRule::free));

        profiles.update(1, 60, 165, 1800, 5, 10, 8000, DayOfWeek.MONDAY, 150);
        assertTrue(useCase.guideFor(1, MONDAY).stream().allMatch(MealRule::free));
    }

    @Test
    void scanner() {
        assertTrue(useCase.scannerAvailable());
        assertThrows(ScanException.class, () -> useCase.scan(null, "image/jpeg"));
        assertThrows(ScanException.class, () -> useCase.scan(new byte[0], "image/jpeg"));
        scannerOn = false;
        assertFalse(useCase.scannerAvailable());
        assertThrows(ScanException.class, () -> useCase.scan(new byte[] {1}, "image/jpeg"));
    }
}
