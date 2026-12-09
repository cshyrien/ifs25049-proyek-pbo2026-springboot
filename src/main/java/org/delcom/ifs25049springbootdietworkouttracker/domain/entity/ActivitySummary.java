package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

/** Total aktivitas lari dan jalan pada satu rentang waktu. */
public record ActivitySummary(
        double totalKm,
        int totalSteps,
        int totalCalories,
        int totalMinutes,
        int avgPaceSecondsPerKm
) {
}
