package com.kisansathi.filter;

import com.kisansathi.enums.FilterOperator;
import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class EntityFilterRegistry {

    private final Map<String, FilterFieldDefinition> fields;

    private EntityFilterRegistry(Map<String, FilterFieldDefinition> fields) {
        this.fields = Collections.unmodifiableMap(fields);
    }

    public static Builder builder() {
        return new Builder();
    }

    public Set<String> getFieldNames() {
        return fields.keySet();
    }

    public FilterFieldDefinition get(String field) {
        FilterFieldDefinition definition = fields.get(field);
        if (definition == null) {
            throw new ApiException(ApiErrorCode.BAD_REQUEST, "Unsupported filter field: " + field);
        }
        return definition;
    }

    public boolean isAllowed(String field) {
        return fields.containsKey(field);
    }

    public void validateOperator(String field, FilterOperator operator) {
        FilterFieldDefinition definition = get(field);
        if (definition.type() == FilterFieldType.STRING) {
            return;
        }
        if (operator == FilterOperator.CONTAINS || operator == FilterOperator.NOT_CONTAINS) {
            throw new ApiException(
                    ApiErrorCode.BAD_REQUEST,
                    "Operator " + operator + " is only allowed on text fields. Field: " + field);
        }
    }

    public static final class Builder {

        private final Map<String, FilterFieldDefinition> fields = new LinkedHashMap<>();

        public Builder string(String field, FilterOperator defaultOperator) {
            fields.put(field, FilterFieldDefinition.string(defaultOperator));
            return this;
        }

        public Builder longField(String field, FilterOperator defaultOperator) {
            fields.put(field, FilterFieldDefinition.longField(defaultOperator));
            return this;
        }

        public Builder doubleField(String field, FilterOperator defaultOperator) {
            fields.put(field, FilterFieldDefinition.doubleField(defaultOperator));
            return this;
        }

        public Builder bool(String field, FilterOperator defaultOperator) {
            fields.put(field, FilterFieldDefinition.bool(defaultOperator));
            return this;
        }

        public Builder enumField(
                String field,
                Class<? extends Enum<?>> enumClass,
                FilterOperator defaultOperator) {
            fields.put(field, FilterFieldDefinition.enumField(enumClass, defaultOperator));
            return this;
        }

        public EntityFilterRegistry build() {
            return new EntityFilterRegistry(fields);
        }
    }
}
