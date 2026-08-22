package com.yaozizhenjun.uba.domain.permission.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RowFilterExpression {

    private final String fieldName;
    private final String fieldLabel;
    private final FilterOperator operator;
    private final FilterValueType rightType;
    private final String rightValue;
    private final String rightLabel;

    public RowFilterExpression(String fieldName,
                               String fieldLabel,
                               FilterOperator operator,
                               FilterValueType rightType,
                               String rightValue,
                               String rightLabel) {
        this.fieldName = requireText(fieldName, "Filter field is required");
        this.fieldLabel = fieldLabel;
        this.operator = requireNonNull(operator, "Filter operator is required");
        this.rightType = requireNonNull(rightType, "Filter value type is required");
        this.rightValue = requireText(rightValue, "Filter value is required");
        this.rightLabel = rightLabel;
    }

    public ResolvedRowFilter resolve(UserPermissionContext userContext) {
        List<String> values;
        if (FilterValueType.USER_ATTRIBUTE.equals(rightType)) {
            Optional<List<String>> resolvedValues = userContext.findAttributeValues(rightValue);
            if (!resolvedValues.isPresent()) {
                return ResolvedRowFilter.alwaysFalse();
            }
            values = resolvedValues.get();
        } else {
            values = parseLiteralValues(rightValue);
        }
        return new ResolvedRowFilter(fieldName, operator, values);
    }

    private List<String> parseLiteralValues(String value) {
        List<String> values = new ArrayList<String>();
        if (FilterOperator.IN.equals(operator) || FilterOperator.NOT_IN.equals(operator)) {
            for (String item : value.split(",")) {
                if (!item.trim().isEmpty()) {
                    values.add(item.trim());
                }
            }
        } else {
            values.add(value);
        }
        return values;
    }

    public String getFieldName() {
        return fieldName;
    }

    public String getFieldLabel() {
        return fieldLabel;
    }

    public FilterOperator getOperator() {
        return operator;
    }

    public FilterValueType getRightType() {
        return rightType;
    }

    public String getRightValue() {
        return rightValue;
    }

    public String getRightLabel() {
        return rightLabel;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private static <T> T requireNonNull(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
