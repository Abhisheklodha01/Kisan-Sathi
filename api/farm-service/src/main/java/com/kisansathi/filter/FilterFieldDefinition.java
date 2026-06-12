package com.kisansathi.filter;

import com.kisansathi.enums.FilterOperator;

public record FilterFieldDefinition(
        FilterFieldType type,
        FilterOperator defaultOperator,
        Class<? extends Enum<?>> enumClass) {

    public static FilterFieldDefinition string(FilterOperator defaultOperator) {
        return new FilterFieldDefinition(FilterFieldType.STRING, defaultOperator, null);
    }

    public static FilterFieldDefinition longField(FilterOperator defaultOperator) {
        return new FilterFieldDefinition(FilterFieldType.LONG, defaultOperator, null);
    }

    public static FilterFieldDefinition doubleField(FilterOperator defaultOperator) {
        return new FilterFieldDefinition(FilterFieldType.DOUBLE, defaultOperator, null);
    }

    public static FilterFieldDefinition bool(FilterOperator defaultOperator) {
        return new FilterFieldDefinition(FilterFieldType.BOOLEAN, defaultOperator, null);
    }

    public static FilterFieldDefinition enumField(
            Class<? extends Enum<?>> enumClass,
            FilterOperator defaultOperator) {
        return new FilterFieldDefinition(FilterFieldType.ENUM, defaultOperator, enumClass);
    }
}
