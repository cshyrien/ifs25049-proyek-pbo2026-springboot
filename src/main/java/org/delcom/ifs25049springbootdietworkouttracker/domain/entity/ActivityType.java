package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

/** Jenis aktivitas kardio yang dilacak. */
public enum ActivityType {
    RUNNING("Lari", 1.0, 1100),
    WALKING("Jalan", 0.5, 1300);

    private final String label;
    private final double kcalPerKgPerKm;
    private final int stepsPerKm;

    ActivityType(String label, double kcalPerKgPerKm, int stepsPerKm) {
        this.label = label;
        this.kcalPerKgPerKm = kcalPerKgPerKm;
        this.stepsPerKm = stepsPerKm;
    }

    public String label() {
        return label;
    }

    /** Perkiraan kalori terbakar per kilogram berat badan per kilometer. */
    public double kcalPerKgPerKm() {
        return kcalPerKgPerKm;
    }

    /** Perkiraan jumlah langkah per kilometer. */
    public int stepsPerKm() {
        return stepsPerKm;
    }
}
