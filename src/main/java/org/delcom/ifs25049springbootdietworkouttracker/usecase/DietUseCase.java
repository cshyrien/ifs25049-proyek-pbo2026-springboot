package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.DailyDiet;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealResult;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealRule;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ScannedFoodItem;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.EntityNotFoundException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ScanException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.guide.CleanEatingGuide;
import org.delcom.ifs25049springbootdietworkouttracker.domain.guide.SnackGuide;
import org.delcom.ifs25049springbootdietworkouttracker.domain.port.IFoodScanner;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IMealLogRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Logika tracker diet: pencatatan makanan, sisa kalori, aturan camilan, dan cheat day. */
public class DietUseCase {
    private final IMealLogRepository meals;
    private final HealthProfileUseCase profiles;
    private final IFoodScanner scanner;

    public DietUseCase(IMealLogRepository meals, HealthProfileUseCase profiles, IFoodScanner scanner) {
        this.meals = meals;
        this.profiles = profiles;
        this.scanner = scanner;
    }

    public boolean scannerAvailable() {
        return scanner.isAvailable();
    }

    /** Memindai foto makanan menjadi daftar item beserta perkiraan kalori. */
    public List<ScannedFoodItem> scan(byte[] image, String mimeType) throws ScanException {
        if (image == null || image.length == 0) {
            throw new ScanException("Foto makanan belum dipilih");
        }
        return scanner.scan(image, mimeType);
    }

    /** Mencatat satu item makanan; aturan camilan hanya memberi peringatan, bukan menolak. */
    public MealResult addMeal(
            int userId,
            LocalDate date,
            MealType type,
            String foodName,
            int calories,
            String photoPath,
            boolean scanned
    ) throws ValidationException {
        if (type == null) {
            throw new ValidationException("Waktu makan wajib dipilih");
        }
        if (foodName == null || foodName.trim().isEmpty()) {
            throw new ValidationException("Nama makanan tidak boleh kosong");
        }
        if (foodName.trim().length() > 150) {
            throw new ValidationException("Nama makanan maksimal 150 karakter");
        }
        if (calories < 1 || calories > 5000) {
            throw new ValidationException("Kalori harus antara 1 dan 5000 kkal");
        }

        HealthProfile profile = profiles.getOrCreate(userId);
        List<String> warnings = new ArrayList<>();
        if (type == MealType.SNACK && !profile.isCheatDay(date)) {
            String name = foodName.trim();
            if (!SnackGuide.isAllowed(name)) {
                warnings.add(name + " tidak ada di daftar camilan yang disarankan");
            }
            int snackTotal = snackCaloriesOn(userId, date) + calories;
            if (snackTotal > profile.getSnackCalorieLimit()) {
                warnings.add("Kalori camilan hari ini " + snackTotal + " kkal melebihi batas "
                        + profile.getSnackCalorieLimit() + " kkal");
            }
        }

        MealLog saved = meals.save(new MealLog(0, userId, date, type, foodName.trim(), calories, photoPath, scanned));
        return new MealResult(saved, warnings);
    }

    public void delete(int userId, int mealId) throws EntityNotFoundException, ValidationException {
        MealLog meal = meals.findById(mealId).orElseThrow(() -> new EntityNotFoundException(mealId));
        if (meal.userId() != userId) {
            throw new ValidationException("Catatan makanan bukan milik pengguna ini");
        }
        meals.deleteById(mealId);
    }

    public List<MealLog> mealsOn(int userId, LocalDate date) {
        return meals.findByUserIdAndDateBetween(userId, date, date);
    }

    /** Ringkasan kalori satu hari: target, total masuk, dan sisa yang masih boleh dikonsumsi. */
    public DailyDiet summary(int userId, LocalDate date) {
        HealthProfile profile = profiles.getOrCreate(userId);
        Map<MealType, Integer> byMeal = new EnumMap<>(MealType.class);
        for (MealType type : MealType.values()) {
            byMeal.put(type, 0);
        }
        int consumed = 0;
        for (MealLog meal : mealsOn(userId, date)) {
            consumed += meal.calories();
            byMeal.merge(meal.mealType(), meal.calories(), Integer::sum);
        }
        int target = profile.getDailyCalorieTarget();
        return new DailyDiet(date, profile.isCheatDay(date), target, consumed, target - consumed, byMeal);
    }

    /** Panduan clean eating untuk tanggal tertentu, mengikuti hari cheat day pengguna. */
    public List<MealRule> guideFor(int userId, LocalDate date) {
        HealthProfile profile = profiles.getOrCreate(userId);
        return CleanEatingGuide.forDay(date.getDayOfWeek(), profile.getCheatDay());
    }

    private int snackCaloriesOn(int userId, LocalDate date) {
        return mealsOn(userId, date).stream()
                .filter(meal -> meal.mealType() == MealType.SNACK)
                .mapToInt(MealLog::calories)
                .sum();
    }
}
