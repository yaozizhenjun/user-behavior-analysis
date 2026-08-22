package com.yaozizhenjun.uba.domain.analysis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FilterCondition {

    private final String field;
    private final String operator;
    private final List<String> values;
    private final boolean alwaysFalse;

    public FilterCondition(String field, String operator, String value) {
        this(field, operator, value == null
                ? Collections.<String>emptyList()
                : Collections.singletonList(value));
    }

    public FilterCondition(String field, String operator, List<String> values) {
        this(field, operator, values, false);
    }

    private FilterCondition(String field, String operator, List<String> values, boolean alwaysFalse) {
        this.field = field;
        this.operator = operator;
        this.values = values == null
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<String>(values));
        this.alwaysFalse = alwaysFalse;
    }

    public static FilterCondition alwaysFalse() {
        return new FilterCondition(null, null, Collections.<String>emptyList(), true);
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

    public boolean isAlwaysFalse() {
        return alwaysFalse;
    }
}
