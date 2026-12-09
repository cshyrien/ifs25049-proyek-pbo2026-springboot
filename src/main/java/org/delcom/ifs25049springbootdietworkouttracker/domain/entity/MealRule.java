package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import java.time.DayOfWeek;

/** Aturan clean eating untuk satu waktu makan pada hari tertentu. */
public record MealRule(DayOfWeek day, MealType mealType, String requirement, int targetCalories, boolean free) {
}
