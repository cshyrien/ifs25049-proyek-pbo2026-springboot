package org.delcom.ifs25049springbootdietworkouttracker.domain.guide;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.AllowedSnack;

import java.util.List;
import java.util.Locale;

/** Daftar camilan yang diperbolehkan dan yang sebaiknya dihindari. */
public final class SnackGuide {
    private static final List<AllowedSnack> ALLOWED = List.of(
            new AllowedSnack("Apel", 95),
            new AllowedSnack("Pisang kecil", 90),
            new AllowedSnack("Almond 10 butir", 70),
            new AllowedSnack("Yogurt plain tanpa gula", 60),
            new AllowedSnack("Edamame rebus", 95),
            new AllowedSnack("Telur rebus", 78),
            new AllowedSnack("Buah beri", 60),
            new AllowedSnack("Timun", 20));

    private static final List<String> AVOID = List.of(
            "Gorengan", "Minuman manis", "Biskuit dan permen", "Keripik kemasan", "Kue dan roti manis");

    private SnackGuide() {
    }

    public static List<AllowedSnack> allowed() {
        return ALLOWED;
    }

    public static List<String> avoid() {
        return AVOID;
    }

    /** Apakah nama makanan cocok dengan salah satu camilan yang diperbolehkan (tidak peka huruf besar). */
    public static boolean isAllowed(String foodName) {
        String lower = foodName.toLowerCase(Locale.ROOT);
        return ALLOWED.stream().anyMatch(snack -> {
            String allowed = snack.name().toLowerCase(Locale.ROOT);
            return lower.contains(allowed) || allowed.contains(lower);
        });
    }
}
