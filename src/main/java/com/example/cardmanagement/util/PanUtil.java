package com.example.cardmanagement.util;

import com.example.cardmanagement.exception.BadRequestException;

public final class PanUtil {
    private PanUtil() {
    }

    public static String extractBin(String pan) {
        validatePan(pan);
        return pan.substring(0, 6);
    }

    public static String maskPan(String pan) {
        validatePan(pan);
        int middleLength = pan.length() - 10;
        return pan.substring(0, 6) + "*".repeat(middleLength) + pan.substring(pan.length() - 4);
    }

    public static String maskNumericToken(String value) {
        if (value == null || !value.matches("\\d{12,19}")) {
            return value;
        }
        return maskPan(value);
    }

    public static void validatePan(String pan) {
        if (pan == null || !pan.matches("\\d{12,19}")) {
            throw new BadRequestException("PAN must contain 12-19 digits");
        }
    }
}
