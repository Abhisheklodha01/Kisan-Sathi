package com.kisansathi.filter;

import com.kisansathi.enums.FilterOperator;
import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import com.kisansathi.wrapper.common.FieldFilter;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class FilterParser {

    private FilterParser() {
    }

    public static List<FieldFilter> parse(
            Object simpleRequest,
            List<String> rawFilters,
            EntityFilterRegistry registry) {
        List<FieldFilter> filters = new ArrayList<>();

        if (rawFilters != null) {
            for (String raw : rawFilters) {
                filters.add(parseRaw(raw, registry));
            }
        }

        if (simpleRequest != null) {
            filters.addAll(fromSimpleRequest(simpleRequest, registry));
        }

        return filters;
    }

    public static FieldFilter parseRaw(String raw, EntityFilterRegistry registry) {
        if (raw == null || raw.isBlank()) {
            throw new ApiException(ApiErrorCode.BAD_REQUEST, "Filter cannot be empty");
        }

        String[] parts = raw.split(":", 3);
        if (parts.length != 3) {
            throw new ApiException(
                    ApiErrorCode.BAD_REQUEST,
                    "Invalid filter format. Use field:OPERATOR:value e.g. cropName:CONTAINS:Gehu");
        }

        String field = parts[0].trim();
        String operatorRaw = parts[1].trim().toUpperCase();
        String value = parts[2].trim();

        if (!registry.isAllowed(field)) {
            throw new ApiException(ApiErrorCode.BAD_REQUEST, "Unsupported filter field: " + field);
        }
        if (value.isBlank()) {
            throw new ApiException(ApiErrorCode.BAD_REQUEST, "Filter value cannot be empty");
        }

        FilterOperator operator;
        try {
            operator = FilterOperator.valueOf(operatorRaw);
        } catch (IllegalArgumentException ex) {
            throw new ApiException(
                    ApiErrorCode.BAD_REQUEST,
                    "Unsupported operator: " + operatorRaw
                            + ". Use EQUAL, NOT_EQUAL, CONTAINS, NOT_CONTAINS");
        }

        registry.validateOperator(field, operator);
        return new FieldFilter(field, operator, value);
    }

    private static List<FieldFilter> fromSimpleRequest(
            Object request,
            EntityFilterRegistry registry) {
        List<FieldFilter> filters = new ArrayList<>();

        for (String field : registry.getFieldNames()) {
            Object value = readProperty(request, field);
            if (value == null || value.toString().isBlank()) {
                continue;
            }

            FilterOperator operator = readOperator(request, field);
            FilterFieldDefinition definition = registry.get(field);
            FilterOperator resolved = operator != null ? operator : definition.defaultOperator();
            registry.validateOperator(field, resolved);

            String stringValue = value instanceof Enum<?> enumValue
                    ? enumValue.name()
                    : value.toString();

            filters.add(new FieldFilter(field, resolved, stringValue.trim()));
        }

        return filters;
    }

    private static Object readProperty(Object request, String field) {
        for (String methodName : getterNames(field)) {
            try {
                Method method = request.getClass().getMethod(methodName);
                return method.invoke(request);
            } catch (ReflectiveOperationException ignored) {
                // try next getter name
            }
        }
        return null;
    }

    private static FilterOperator readOperator(Object request, String field) {
        String opField = field + "Op";
        for (String methodName : getterNames(opField)) {
            try {
                Method method = request.getClass().getMethod(methodName);
                Object value = method.invoke(request);
                return value instanceof FilterOperator filterOperator ? filterOperator : null;
            } catch (ReflectiveOperationException ignored) {
                // try next getter name
            }
        }
        return null;
    }

    private static List<String> getterNames(String property) {
        String capitalized = Character.toUpperCase(property.charAt(0)) + property.substring(1);
        return List.of("get" + capitalized, "is" + capitalized);
    }
}
