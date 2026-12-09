package org.delcom.ifs25049springbootdietworkouttracker.adapter.presenter;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.DailyDiet;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.DateRange;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealType;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthPresenterTest {
    private final HealthPresenter presenter = new HealthPresenter();

    @Test
    void numbersUseIndonesianFormat() {
        assertEquals("1.250 kkal", presenter.formatKcal(1250));
        assertEquals("8.500", presenter.formatNumber(8500));
        assertEquals("5,2 km", presenter.formatKm(5.2));
    }

    @Test
    void paceAndDuration() {
        assertEquals("5:30 /km", presenter.formatPace(330));
        assertEquals("6:05 /km", presenter.formatPace(365));
        assertEquals("-", presenter.formatPace(0));
        assertEquals("45 mnt", presenter.formatDuration(45));
        assertEquals("1 j 05 mnt", presenter.formatDuration(65));
    }

    @Test
    void percent() {
        assertEquals(50, presenter.percent(5, 10));
        assertEquals(150, presenter.percent(15, 10));
        assertEquals(0, presenter.percent(5, 0));
        assertEquals("50%", presenter.formatPercent(1, 2));
    }

    @Test
    void datesAndTimes() {
        LocalDate saturday = LocalDate.of(2026, 11, 14);
        assertEquals("Sabtu, 14 November 2026", presenter.formatDate(saturday));
        assertEquals("Sabtu, 14 November 2026", presenter.formatRange(new DateRange(saturday, saturday)));
        assertEquals("9 Nov - 15 Nov 2026",
                presenter.formatRange(new DateRange(LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15))));
        assertEquals("08:05", presenter.formatTime(LocalTime.of(8, 5)));
        assertEquals("Senin", presenter.dayName(DayOfWeek.MONDAY));
    }

    @Test
    void greetings() {
        assertEquals("Selamat pagi", presenter.greeting(LocalTime.of(7, 0)));
        assertEquals("Selamat siang", presenter.greeting(LocalTime.of(12, 0)));
        assertEquals("Selamat sore", presenter.greeting(LocalTime.of(16, 0)));
        assertEquals("Selamat malam", presenter.greeting(LocalTime.of(20, 0)));
    }

    @Test
    void bmiCategories() {
        assertEquals("Kurus", presenter.bmiCategory(17));
        assertEquals("Normal", presenter.bmiCategory(22));
        assertEquals("Kelebihan berat badan", presenter.bmiCategory(27));
        assertEquals("Obesitas", presenter.bmiCategory(32));
    }

    @Test
    void remainingText() {
        LocalDate day = LocalDate.of(2026, 11, 16);
        var byMeal = new EnumMap<MealType, Integer>(MealType.class);
        assertEquals("Sisa 1.605 kkal lagi",
                presenter.remainingText(new DailyDiet(day, false, 1800, 195, 1605, byMeal)));
        assertEquals("Melebihi target 200 kkal",
                presenter.remainingText(new DailyDiet(day, false, 1800, 2000, -200, byMeal)));
        assertEquals("Cheat day: bebas makan hari ini",
                presenter.remainingText(new DailyDiet(day, true, 1800, 2000, -200, byMeal)));
    }
}
