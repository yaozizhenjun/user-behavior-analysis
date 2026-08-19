package com.yaozizhenjun.uba.domain.query.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QueryFilter {

    private final String field;
    private final String operator;
    private final List<String> values;

    public QueryFilter(String field, String operator, String value) {
        this(field, operator, value == null
                ? Collections.<String>emptyList()
                : Collections.singletonList(value));
    }

    public QueryFilter(String field, String operator, List<String> values) {
        this.field = field;
        this.operator = operator;
        this.values = values == null
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<String>(values));
    }

    public String getField() {
        return field;
    }

    public String getOperator() {
        return operator;
    }

    public String getValue() {
        return values.isEmpty() ? null : values.get(0);
    }

    public List<String> getValues() {
        return values;
    }
}
