package com.kisansathi.filter;

import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;

public final class FilterValueParser {

    private FilterValueParser() {
    }

    public static Object parse(FilterFieldDefinition definition, String value) {
        return switch (definition.type()) {
            case STRING -> value;
            case LONG -> Long.valueOf(value);
            case DOUBLE -> Double.valueOf(value);
            case BOOLEAN -> Boolean.valueOf(value);
            case ENUM -> parseEnum(definition, value);
        };
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object parseEnum(FilterFieldDefinition definition, String value) {
        if (definition.enumClass() == null) {
            throw new ApiException(ApiErrorCode.BAD_REQUEST, "Enum class not configured for field");
        }
        try {
            return Enum.valueOf((Class) definition.enumClass(), value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException(
                    ApiErrorCode.BAD_REQUEST,
                    "Invalid enum value: " + value);
        }
    }
}
