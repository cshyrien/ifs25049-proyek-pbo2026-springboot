package org.delcom.ifs25049springbootdietworkouttracker.adapter.presenter;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.DailyDiet;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.DateRange;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;

/**
 * Presenter yang memformat angka dan tanggal menjadi teks siap tampil berbahasa Indonesia.
 * Memisahkan urusan tampilan dari entity dan use case.
 */
public class HealthPresenter {
    private static final Locale ID = Locale.of("id", "ID");
    private static final String[] DAYS = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
    private static final String[] MONTHS = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"};

    /** Contoh: 1.250 kkal. */
    public String formatKcal(int calories) {
        return NumberFormat.getIntegerInstance(ID).format(calories) + " kkal";
    }

    /** Bilangan bulat dengan pemisah ribuan titik, contoh: 8.500. */
    public String formatNumber(int value) {
        return NumberFormat.getIntegerInstance(ID).format(value);
    }

    /** Contoh: 5,2 km. */
    public String formatKm(double km) {
        return String.format(ID, "%.1f km", km);
    }

    /** Contoh: 5:30 /km; tanda - bila belum ada data. */
    public String formatPace(int secondsPerKm) {
        if (secondsPerKm <= 0) {
            return "-";
        }
        return String.format("%d:%02d /km", secondsPerKm / 60, secondsPerKm % 60);
    }

    /** Contoh: 45 mnt atau 1 j 05 mnt. */
    public String formatDuration(int minutes) {
        if (minutes >= 60) {
            return String.format("%d j %02d mnt", minutes / 60, minutes % 60);
        }
        return minutes + " mnt";
    }

    /** Persentase pencapaian (bisa lebih dari 100); 0 bila target tidak ada. */
    public int percent(double value, double target) {
        if (target <= 0) {
            return 0;
        }
        return (int) Math.round(value * 100.0 / target);
    }

    public String formatPercent(double value, double target) {
        return percent(value, target) + "%";
    }

    /** Contoh: Sabtu, 14 November 2026. */
    public String formatDate(LocalDate date) {
        return DAYS[date.getDayOfWeek().getValue() - 1] + ", " + date.getDayOfMonth() + " "
                + MONTHS[date.getMonthValue() - 1] + " " + date.getYear();
    }

    /** Contoh: 9 Nov - 15 Nov 2026. */
    public String formatRange(DateRange range) {
        if (range.start().equals(range.end())) {
            return formatDate(range.start());
        }
        return range.start().getDayOfMonth() + " " + shortMonth(range.start()) + " - "
                + range.end().getDayOfMonth() + " " + shortMonth(range.end()) + " " + range.end().getYear();
    }

    public String formatTime(LocalTime time) {
        return String.format("%02d:%02d", time.getHour(), time.getMinute());
    }

    public String dayName(java.time.DayOfWeek day) {
        return DAYS[day.getValue() - 1];
    }

    public String greeting(LocalTime now) {
        int hour = now.getHour();
        if (hour < 11) {
            return "Selamat pagi";
        }
        if (hour < 15) {
            return "Selamat siang";
        }
        if (hour < 18) {
            return "Selamat sore";
        }
        return "Selamat malam";
    }

    /** Kategori BMI menurut batas umum WHO. */
    public String bmiCategory(double bmi) {
        if (bmi < 18.5) {
            return "Kurus";
        }
        if (bmi < 25) {
            return "Normal";
        }
        if (bmi < 30) {
            return "Kelebihan berat badan";
        }
        return "Obesitas";
    }

    /** Teks sisa kalori hari ini. */
    public String remainingText(DailyDiet diet) {
        if (diet.cheatDay()) {
            return "Cheat day: bebas makan hari ini";
        }
        if (diet.remaining() >= 0) {
            return "Sisa " + formatKcal(diet.remaining()) + " lagi";
        }
        return "Melebihi target " + formatKcal(-diet.remaining());
    }

    private static String shortMonth(LocalDate date) {
        return MONTHS[date.getMonthValue() - 1].substring(0, 3);
    }
}
