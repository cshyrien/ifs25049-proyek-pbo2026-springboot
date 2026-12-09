package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

/** Satu kelompok data pada grafik laporan (waktu makan, hari, atau tanggal). */
public record ReportBucket(String label, int caloriesIn, int caloriesBurned) {
}
