package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InputParserTest {

    @Test
    void parsesDecimalWithCommaOrDot() throws Exception {
        assertEquals(5.2, InputParser.parseDecimal("5,2", "Jarak"), 0.0001);
        assertEquals(5.2, InputParser.parseDecimal(" 5.2 ", "Jarak"), 0.0001);
    }

    @Test
    void rejectsInvalidDecimal() {
        assertThrows(ValidationException.class, () -> InputParser.parseDecimal(null, "Jarak"));
        assertThrows(ValidationException.class, () -> InputParser.parseDecimal("  ", "Jarak"));
        assertThrows(ValidationException.class, () -> InputParser.parseDecimal("abc", "Jarak"));
        assertThrows(ValidationException.class, () -> InputParser.parseDecimal("NaN", "Jarak"));
        assertThrows(ValidationException.class, () -> InputParser.parseDecimal("Infinity", "Jarak"));
    }

    @Test
    void parsesInteger() throws Exception {
        assertEquals(42, InputParser.parseInteger(" 42 ", "Kalori"));
        assertThrows(ValidationException.class, () -> InputParser.parseInteger("4.2", "Kalori"));
        assertThrows(ValidationException.class, () -> InputParser.parseInteger("", "Kalori"));
        assertThrows(ValidationException.class, () -> InputParser.parseInteger("abc", "Kalori"));
    }
}
