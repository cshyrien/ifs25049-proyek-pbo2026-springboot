package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IHealthProfileRepository;

import java.time.DayOfWeek;

/** Mengelola data tubuh dan target pengguna. */
public class HealthProfileUseCase {
    private final IHealthProfileRepository repository;

    public HealthProfileUseCase(IHealthProfileRepository repository) {
        this.repository = repository;
    }

    /** Mengambil profil pengguna; dibuat dengan nilai awal bila belum ada. */
    public HealthProfile getOrCreate(int userId) {
        return repository.findByUserId(userId)
                .orElseGet(() -> repository.save(HealthProfile.defaultFor(userId)));
    }

    public HealthProfile update(
            int userId,
            double weightKg,
            double heightCm,
            int dailyCalorieTarget,
            int weeklyWorkoutTarget,
            double weeklyDistanceTargetKm,
            int dailyStepsTarget,
            DayOfWeek cheatDay,
            int snackCalorieLimit
    ) throws ValidationException {
        requireRange(weightKg, 20, 400, "Berat badan (kg)");
        requireRange(heightCm, 80, 260, "Tinggi badan (cm)");
        if (dailyCalorieTarget < 1200 || dailyCalorieTarget > 6000) {
            throw new ValidationException("Target kalori harian harus 1200 sampai 6000 kkal demi kesehatan");
        }
        requireRange(weeklyWorkoutTarget, 0, 7, "Target latihan per minggu");
        requireRange(weeklyDistanceTargetKm, 0, 500, "Target jarak per minggu (km)");
        requireRange(dailyStepsTarget, 0, 100000, "Target langkah harian");
        requireRange(snackCalorieLimit, 0, 1000, "Batas kalori camilan");
        if (cheatDay == null) {
            throw new ValidationException("Hari cheat day wajib dipilih");
        }

        HealthProfile profile = getOrCreate(userId);
        profile.update(weightKg, heightCm, dailyCalorieTarget, weeklyWorkoutTarget,
                weeklyDistanceTargetKm, dailyStepsTarget, cheatDay, snackCalorieLimit);
        repository.update(profile);
        return profile;
    }

    private static void requireRange(double value, double min, double max, String field)
            throws ValidationException {
        if (value < min || value > max) {
            throw new ValidationException(field + " harus antara " + trim(min) + " dan " + trim(max));
        }
    }

    private static String trim(double value) {
        return value == Math.floor(value) ? String.valueOf((long) value) : String.valueOf(value);
    }
}
