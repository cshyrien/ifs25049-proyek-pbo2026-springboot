package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import java.time.LocalDate;
import java.util.Map;

/** Ringkasan asupan kalori satu hari terhadap targetnya. */
public record DailyDiet(
        LocalDate date,
        boolean cheatDay,
        int target,
        int consumed,
        int remaining,
        Map<MealType, Integer> byMeal
) {
}
