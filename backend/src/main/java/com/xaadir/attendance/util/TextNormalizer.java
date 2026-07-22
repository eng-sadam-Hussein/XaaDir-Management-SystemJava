package com.xaadir.attendance.util;

public final class TextNormalizer {
    private TextNormalizer() {}

    public static String required(String value) {
        return value == null ? null : value.trim();
    }

    public static String optional(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
