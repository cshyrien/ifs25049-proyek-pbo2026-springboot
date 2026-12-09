package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import java.util.List;

/** Hasil pencatatan makanan beserta peringatan aturan camilan (bila ada). */
public record MealResult(MealLog meal, List<String> warnings) {
}
