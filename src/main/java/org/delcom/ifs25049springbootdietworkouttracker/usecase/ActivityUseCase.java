package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivitySummary;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.EntityNotFoundException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IActivityLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.service.CalorieCalculator;

import java.time.LocalDate;
import java.util.List;

/** Logika tracker lari dan jalan: jarak, durasi, pace, langkah, dan kalori. */
public class ActivityUseCase {
    private static final int MIN_PACE_SECONDS_PER_KM = 120;

    private final IActivityLogRepository logs;
    private final HealthProfileUseCase profiles;

    public ActivityUseCase(IActivityLogRepository logs, HealthProfileUseCase profiles) {
        this.logs = logs;
        this.profiles = profiles;
    }

    /**
     * Mencatat satu sesi. Langkah yang kosong (0 atau kurang) diperkirakan dari jarak,
     * dan kalori dihitung dari berat badan pada profil pengguna.
     */
    public ActivityLog log(
            int userId,
            LocalDate date,
            ActivityType type,
            double distanceKm,
            int durationMinutes,
            int steps
    ) throws ValidationException {
        if (type == null) {
            throw new ValidationException("Jenis aktivitas wajib dipilih");
        }
        if (distanceKm < 0.1 || distanceKm > 200) {
            throw new ValidationException("Jarak harus antara 0,1 dan 200 km");
        }
        if (durationMinutes < 1 || durationMinutes > 1440) {
            throw new ValidationException("Durasi harus antara 1 dan 1440 menit");
        }
        if (steps > 200000) {
            throw new ValidationException("Jumlah langkah terlalu besar");
        }
        if (CalorieCalculator.paceSecondsPerKm(durationMinutes, distanceKm) < MIN_PACE_SECONDS_PER_KM) {
            throw new ValidationException("Pace terlalu cepat (di bawah 2:00 per km), periksa jarak dan durasi");
        }

        HealthProfile profile = profiles.getOrCreate(userId);
        int finalSteps = steps > 0 ? steps : CalorieCalculator.estimateSteps(type, distanceKm);
        int calories = CalorieCalculator.activityCalories(type, profile.getWeightKg(), distanceKm);
        return logs.save(new ActivityLog(0, userId, type, date, distanceKm, durationMinutes, finalSteps, calories));
    }

    public void delete(int userId, int logId) throws EntityNotFoundException, ValidationException {
        ActivityLog log = logs.findById(logId).orElseThrow(() -> new EntityNotFoundException(logId));
        if (log.userId() != userId) {
            throw new ValidationException("Catatan aktivitas bukan milik pengguna ini");
        }
        logs.deleteById(logId);
    }

    public List<ActivityLog> logsBetween(int userId, LocalDate from, LocalDate to) {
        return logs.findByUserIdAndDateBetween(userId, from, to);
    }

    public ActivitySummary summary(int userId, LocalDate from, LocalDate to) {
        double km = 0;
        int steps = 0;
        int calories = 0;
        int minutes = 0;
        for (ActivityLog log : logs.findByUserIdAndDateBetween(userId, from, to)) {
            km += log.distanceKm();
            steps += log.steps();
            calories += log.caloriesBurned();
            minutes += log.durationMinutes();
        }
        return new ActivitySummary(km, steps, calories, minutes, CalorieCalculator.paceSecondsPerKm(minutes, km));
    }
}
