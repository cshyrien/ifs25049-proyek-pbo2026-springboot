package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/** Periode laporan progres. */
public enum ReportPeriod {
    DAILY("Harian"),
    WEEKLY("Mingguan"),
    MONTHLY("Bulanan");

    private final String label;

    ReportPeriod(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Rentang tanggal periode yang memuat tanggal acuan (minggu dimulai hari Senin). */
    public DateRange rangeOf(LocalDate reference) {
        return switch (this) {
            case DAILY -> new DateRange(reference, reference);
            case WEEKLY -> {
                LocalDate monday = reference.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                yield new DateRange(monday, monday.plusDays(6));
            }
            case MONTHLY -> new DateRange(
                    reference.withDayOfMonth(1),
                    reference.with(TemporalAdjusters.lastDayOfMonth()));
        };
    }
}
