package org.delcom.ifs25049springbootdietworkouttracker.domain.guide;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealRule;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealType;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Jadwal clean eating mingguan; hari cheat day bebas makan apa saja. */
public final class CleanEatingGuide {
    private static final String BREAKFAST = "2 telur rebus + sayur (bayam/brokoli) + sumber protein";
    private static final int BREAKFAST_KCAL = 350;
    private static final Map<DayOfWeek, String[]> MAIN_MEALS = new EnumMap<>(DayOfWeek.class);
    private static final Map<DayOfWeek, int[]> MAIN_KCAL = new EnumMap<>(DayOfWeek.class);

    static {
        put(DayOfWeek.MONDAY, "Dada ayam panggang + nasi merah 1/2 porsi + tumis sayur", 500,
                "Ikan kukus + sayur rebus", 400);
        put(DayOfWeek.TUESDAY, "Daging sapi tanpa lemak + sayur hijau + ubi rebus", 500,
                "Tempe/tahu panggang + salad sayur", 380);
        put(DayOfWeek.WEDNESDAY, "Ikan panggang + nasi merah 1/2 porsi + sayur", 480,
                "Telur dadar sayur + sup bening", 380);
        put(DayOfWeek.THURSDAY, "Ayam rebus suwir + kentang rebus + brokoli", 500,
                "Udang tumis sayur (minyak sedikit)", 400);
        put(DayOfWeek.FRIDAY, "Daging tanpa lemak + nasi merah 1/2 porsi + sayur", 520,
                "Ikan atau tahu + salad sayur", 380);
        put(DayOfWeek.SATURDAY, "Sate ayam tanpa kulit (6 tusuk) + lalapan", 500,
                "Sup ayam sayur", 380);
        put(DayOfWeek.SUNDAY, "Ayam atau ikan panggang + sayur + ubi", 500,
                "Telur + sayur kukus", 380);
    }

    private CleanEatingGuide() {
    }

    private static void put(DayOfWeek day, String lunch, int lunchKcal, String dinner, int dinnerKcal) {
        MAIN_MEALS.put(day, new String[] {lunch, dinner});
        MAIN_KCAL.put(day, new int[] {lunchKcal, dinnerKcal});
    }

    /** Aturan makan tiga waktu pada hari tertentu; hari cheat day mengembalikan aturan bebas. */
    public static List<MealRule> forDay(DayOfWeek day, DayOfWeek cheatDay) {
        List<MealRule> rules = new ArrayList<>();
        if (day == cheatDay) {
            String free = "Cheat day: bebas makan apa saja, nikmati dengan porsi yang sadar";
            rules.add(new MealRule(day, MealType.BREAKFAST, free, 0, true));
            rules.add(new MealRule(day, MealType.LUNCH, free, 0, true));
            rules.add(new MealRule(day, MealType.DINNER, free, 0, true));
            return rules;
        }
        String[] meals = MAIN_MEALS.get(day);
        int[] kcal = MAIN_KCAL.get(day);
        rules.add(new MealRule(day, MealType.BREAKFAST, BREAKFAST, BREAKFAST_KCAL, false));
        rules.add(new MealRule(day, MealType.LUNCH, meals[0], kcal[0], false));
        rules.add(new MealRule(day, MealType.DINNER, meals[1], kcal[1], false));
        return rules;
    }
}
