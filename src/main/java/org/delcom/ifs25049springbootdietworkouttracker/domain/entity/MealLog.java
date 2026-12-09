package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import java.time.LocalDate;

/** Catatan satu item makanan. Foto dan penanda hasil pemindaian bersifat opsional. */
public record MealLog(
        int id,
        int userId,
        LocalDate date,
        MealType mealType,
        String foodName,
        int calories,
        String photoPath,
        boolean scanned
) {
    public MealLog withId(int newId) {
        return new MealLog(newId, userId, date, mealType, foodName, calories, photoPath, scanned);
    }
}
