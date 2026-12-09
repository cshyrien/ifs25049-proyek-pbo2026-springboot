package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Rentang tanggal inklusif (awal dan akhir ikut dihitung). */
public record DateRange(LocalDate start, LocalDate end) {

    /** Jumlah hari dalam rentang, termasuk hari awal dan akhir. */
    public int days() {
        return (int) ChronoUnit.DAYS.between(start, end) + 1;
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(start) && !date.isAfter(end);
    }
}
