package com.kisansathi.filter;

import com.kisansathi.enums.FilterOperator;
import com.kisansathi.wrapper.common.FieldFilter;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class DynamicSpecification {

    private DynamicSpecification() {
    }

    public static <T> Specification<T> build(
            List<FieldFilter> filters,
            EntityFilterRegistry registry) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            for (FieldFilter filter : filters) {
                FilterFieldDefinition definition = registry.get(filter.getField());
                predicates.add(buildPredicate(root, criteriaBuilder, filter, definition));
            }
            query.orderBy(criteriaBuilder.desc(root.get("createdAt")));
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static <T> Predicate buildPredicate(
            Root<T> root,
            CriteriaBuilder criteriaBuilder,
            FieldFilter filter,
            FilterFieldDefinition definition) {
        String field = filter.getField();
        FilterOperator operator = filter.getOperator();
        Object parsedValue = FilterValueParser.parse(definition, filter.getValue());

        return switch (definition.type()) {
            case STRING -> buildStringPredicate(root, criteriaBuilder, field, operator, (String) parsedValue);
            case LONG -> buildComparablePredicate(
                    root.get(field), criteriaBuilder, operator, (Long) parsedValue);
            case DOUBLE -> buildComparablePredicate(
                    root.get(field), criteriaBuilder, operator, (Double) parsedValue);
            case BOOLEAN -> buildBooleanPredicate(
                    root, criteriaBuilder, field, operator, (Boolean) parsedValue);
            case ENUM -> buildEnumPredicate(
                    root, criteriaBuilder, field, operator, (Enum<?>) parsedValue);
        };
    }

    private static <T> Predicate buildStringPredicate(
            Root<T> root,
            CriteriaBuilder criteriaBuilder,
            String field,
            FilterOperator operator,
            String value) {
        Expression<String> expression = criteriaBuilder.lower(root.get(field));
        String normalized = value.toLowerCase();
        return switch (operator) {
            case EQUAL -> criteriaBuilder.equal(expression, normalized);
            case NOT_EQUAL -> criteriaBuilder.notEqual(expression, normalized);
            case CONTAINS -> criteriaBuilder.like(expression, "%" + normalized + "%");
            case NOT_CONTAINS -> criteriaBuilder.notLike(expression, "%" + normalized + "%");
        };
    }

    private static <T, V extends Comparable<? super V>> Predicate buildComparablePredicate(
            Expression<V> expression,
            CriteriaBuilder criteriaBuilder,
            FilterOperator operator,
            V value) {
        return switch (operator) {
            case EQUAL -> criteriaBuilder.equal(expression, value);
            case NOT_EQUAL -> criteriaBuilder.notEqual(expression, value);
            default -> throw new IllegalArgumentException("Unsupported operator: " + operator);
        };
    }

    private static <T> Predicate buildEnumPredicate(
            Root<T> root,
            CriteriaBuilder criteriaBuilder,
            String field,
            FilterOperator operator,
            Enum<?> value) {
        Expression<Enum<?>> expression = root.get(field);
        return switch (operator) {
            case EQUAL -> criteriaBuilder.equal(expression, value);
            case NOT_EQUAL -> criteriaBuilder.notEqual(expression, value);
            default -> throw new IllegalArgumentException("Unsupported operator for enum: " + operator);
        };
    }

    private static <T> Predicate buildBooleanPredicate(
            Root<T> root,
            CriteriaBuilder criteriaBuilder,
            String field,
            FilterOperator operator,
            Boolean value) {
        Expression<Boolean> expression = root.get(field);
        return switch (operator) {
            case EQUAL -> criteriaBuilder.equal(expression, value);
            case NOT_EQUAL -> criteriaBuilder.notEqual(expression, value);
            default -> throw new IllegalArgumentException("Unsupported operator for boolean: " + operator);
        };
    }
}
