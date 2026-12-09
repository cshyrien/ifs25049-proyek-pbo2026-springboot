package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ExerciseUnit;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ReportPeriod;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WeeklyWorkoutProgress;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutGuideItem;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutTask;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.EntityNotFoundException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.guide.WorkoutGuide;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IWorkoutLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.service.CalorieCalculator;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Logika tracker workout: panduan harian, penandaan selesai, dan progres mingguan. */
public class WorkoutUseCase {
    private final IWorkoutLogRepository logs;
    private final HealthProfileUseCase profiles;

    public WorkoutUseCase(IWorkoutLogRepository logs, HealthProfileUseCase profiles) {
        this.logs = logs;
        this.profiles = profiles;
    }

    /** Panduan workout pada tanggal tertentu beserta status selesai tiap latihan. */
    public List<WorkoutTask> planFor(int userId, LocalDate date) {
        List<WorkoutLog> done = logs.findByUserIdAndDateBetween(userId, date, date);
        return WorkoutGuide.forDay(date.getDayOfWeek()).stream()
                .map(item -> {
                    Optional<WorkoutLog> match = done.stream()
                            .filter(log -> log.exerciseName().equalsIgnoreCase(item.exerciseName()))
                            .findFirst();
                    return new WorkoutTask(item, match.isPresent(), match.map(WorkoutLog::id).orElse(0));
                })
                .toList();
    }

    /** Menandai satu latihan panduan selesai sesuai targetnya. */
    public WorkoutLog complete(int userId, LocalDate date, WorkoutGuideItem item) throws ValidationException {
        boolean already = planFor(userId, date).stream()
                .anyMatch(task -> task.done() && task.item().equals(item));
        if (already) {
            throw new ValidationException("Latihan " + item.exerciseName() + " sudah ditandai selesai");
        }
        return logs.save(new WorkoutLog(0, userId, date, item.exerciseName(), item.target(),
                item.unit(), item.estimatedCalories()));
    }

    /** Mencatat latihan di luar panduan. */
    public WorkoutLog logCustom(int userId, LocalDate date, String name, int amount, ExerciseUnit unit)
            throws ValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Nama latihan tidak boleh kosong");
        }
        if (name.trim().length() > 100) {
            throw new ValidationException("Nama latihan maksimal 100 karakter");
        }
        if (amount <= 0 || amount > 100000) {
            throw new ValidationException("Jumlah latihan harus lebih dari 0");
        }
        if (unit == null) {
            throw new ValidationException("Satuan latihan wajib dipilih");
        }
        int calories = CalorieCalculator.exerciseCalories(amount, CalorieCalculator.defaultKcalPerUnit(unit));
        return logs.save(new WorkoutLog(0, userId, date, name.trim(), amount, unit, calories));
    }

    /** Membatalkan catatan latihan milik pengguna. */
    public void undo(int userId, int logId) throws EntityNotFoundException, ValidationException {
        WorkoutLog log = logs.findById(logId).orElseThrow(() -> new EntityNotFoundException(logId));
        if (log.userId() != userId) {
            throw new ValidationException("Catatan latihan bukan milik pengguna ini");
        }
        logs.deleteById(logId);
    }

    public List<WorkoutLog> logsBetween(int userId, LocalDate from, LocalDate to) {
        return logs.findByUserIdAndDateBetween(userId, from, to);
    }

    /** Progres minggu yang memuat tanggal acuan terhadap target latihan per minggu. */
    public WeeklyWorkoutProgress weekly(int userId, LocalDate reference) {
        var range = ReportPeriod.WEEKLY.rangeOf(reference);
        List<WorkoutLog> week = logs.findByUserIdAndDateBetween(userId, range.start(), range.end());
        Set<LocalDate> days = new HashSet<>();
        int calories = 0;
        for (WorkoutLog log : week) {
            days.add(log.date());
            calories += log.caloriesBurned();
        }
        HealthProfile profile = profiles.getOrCreate(userId);
        return new WeeklyWorkoutProgress(days.size(), profile.getWeeklyWorkoutTarget(), calories);
    }
}
