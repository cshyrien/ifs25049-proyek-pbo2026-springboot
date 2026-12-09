package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;

/** Mengubah teks isian pengguna menjadi angka dengan pesan kesalahan yang jelas. */
public final class InputParser {

    private InputParser() {
    }

    /** Bilangan desimal; koma dan titik sama-sama diterima sebagai pemisah desimal. */
    public static double parseDecimal(String text, String fieldName) throws ValidationException {
        String cleaned = requireText(text, fieldName).replace(',', '.');
        try {
            double value = Double.parseDouble(cleaned);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new ValidationException(fieldName + " harus berupa angka");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new ValidationException(fieldName + " harus berupa angka");
        }
    }

    /** Bilangan bulat tanpa pecahan. */
    public static int parseInteger(String text, String fieldName) throws ValidationException {
        String cleaned = requireText(text, fieldName);
        try {
            return Integer.parseInt(cleaned);
        } catch (NumberFormatException ex) {
            throw new ValidationException(fieldName + " harus berupa bilangan bulat");
        }
    }

    private static String requireText(String text, String fieldName) throws ValidationException {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException(fieldName + " tidak boleh kosong");
        }
        return text.trim();
    }
}
