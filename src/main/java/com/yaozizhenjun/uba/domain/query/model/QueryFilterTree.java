package com.yaozizhenjun.uba.domain.query.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QueryFilterTree {

    private final String relation;
    private final List<QueryFilter> filters;
    private final List<QueryFilterTree> groups;

    public QueryFilterTree(String relation,
                           List<QueryFilter> filters,
                           List<QueryFilterTree> groups) {
        this.relation = normalizeRelation(relation);
        this.filters = filters == null
                ? Collections.<QueryFilter>emptyList()
                : Collections.unmodifiableList(new ArrayList<QueryFilter>(filters));
        this.groups = groups == null
                ? Collections.<QueryFilterTree>emptyList()
                : Collections.unmodifiableList(new ArrayList<QueryFilterTree>(groups));
    }

    public static QueryFilterTree allOf(List<QueryFilter> filters) {
        return new QueryFilterTree("AND", filters, Collections.<QueryFilterTree>emptyList());
    }

    public String getRelation() {
        return relation;
    }

    public List<QueryFilter> getFilters() {
        return filters;
    }

    public List<QueryFilterTree> getGroups() {
        return groups;
    }

    public List<QueryFilter> flatten() {
        List<QueryFilter> flattened = new ArrayList<QueryFilter>(filters);
        for (QueryFilterTree group : groups) {
            flattened.addAll(group.flatten());
        }
        return Collections.unmodifiableList(flattened);
    }

    public boolean isEmpty() {
        if (!filters.isEmpty()) {
            return false;
        }
        for (QueryFilterTree group : groups) {
            if (!group.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static String normalizeRelation(String relation) {
        String normalized = relation == null ? "AND" : relation.trim().toUpperCase();
        if (!"AND".equals(normalized) && !"OR".equals(normalized)) {
            throw new IllegalArgumentException("Unsupported query filter relation: " + relation);
        }
        return normalized;
    }
}
