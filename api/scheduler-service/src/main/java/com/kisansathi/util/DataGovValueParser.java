package com.kisansathi.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

public final class DataGovValueParser {

    private static final List<DateTimeFormatter> DATE_FORMATTERS = List.of(
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"));

    private DataGovValueParser() {
    }

    public static String normalizeText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static BigDecimal parsePrice(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        return parsePrice(value.toString());
    }

    public static BigDecimal parsePrice(String value) {
        String normalized = normalizeText(value);
        if (normalized == null || isNotAvailable(normalized)) {
            return null;
        }

        String numeric = normalized.replace(",", "");
        try {
            return new BigDecimal(numeric);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static LocalDate parseDate(String value) {
        String normalized = normalizeText(value);
        if (normalized == null || isNotAvailable(normalized)) {
            return null;
        }

        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(normalized, formatter);
            } catch (DateTimeParseException ignored) {
                // try next format
            }
        }
        return null;
    }

    private static boolean isNotAvailable(String value) {
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.equals("na")
                || lower.equals("n/a")
                || lower.equals("null")
                || lower.equals("-");
    }
}
