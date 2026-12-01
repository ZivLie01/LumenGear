package com.lumengear.support;

public final class Texts {

    private Texts() {
    }

    public static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
