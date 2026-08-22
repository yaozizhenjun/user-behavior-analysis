package com.yaozizhenjun.uba.domain.permission.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResolvedRowFilter {

    private final String fieldName;
    private final FilterOperator operator;
    private final List<String> values;
    private final boolean alwaysFalse;

    public ResolvedRowFilter(String fieldName, FilterOperator operator, List<String> values) {
        this(fieldName, operator, values, false);
    }

    private ResolvedRowFilter(String fieldName,
                              FilterOperator operator,
                              List<String> values,
                              boolean alwaysFalse) {
        this.fieldName = fieldName;
        this.operator = operator;
        this.values = values == null
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<String>(values));
        this.alwaysFalse = alwaysFalse;
    }

    public static ResolvedRowFilter alwaysFalse() {
        return new ResolvedRowFilter(null, null, Collections.<String>emptyList(), true);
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

    public boolean isAlwaysFalse() {
        return alwaysFalse;
    }
}
