package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

/** Satuan target latihan. */
public enum ExerciseUnit {
    REPS("x"),
    SECONDS("detik"),
    MINUTES("menit");

    private final String suffix;

    ExerciseUnit(String suffix) {
        this.suffix = suffix;
    }

    /** Teks singkat yang ditulis setelah angka, misalnya 100 x atau 60 detik. */
    public String suffix() {
        return suffix;
    }
}
