package com.yaozizhenjun.uba.domain.permission.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResolvedRowFilter {

    private final String fieldName;
    private final FilterOperator operator;
    private final List<String> values;

    public ResolvedRowFilter(String fieldName, FilterOperator operator, List<String> values) {
        this.fieldName = fieldName;
        this.operator = operator;
        this.values = values == null
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<String>(values));
    }

    public String getFieldName() {
        return fieldName;
    }

    public FilterOperator getOperator() {
        return operator;
    }

    public List<String> getValues() {
        return values;
    }
}
