package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

/** Waktu makan dalam sehari. */
public enum MealType {
    BREAKFAST("Sarapan"),
    LUNCH("Makan Siang"),
    DINNER("Makan Malam"),
    SNACK("Camilan");

    private final String label;

    MealType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
