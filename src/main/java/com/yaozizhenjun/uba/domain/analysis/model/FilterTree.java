package com.yaozizhenjun.uba.domain.analysis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FilterTree {

    private final String relation;
    private final List<FilterCondition> conditions;
    private final List<FilterTree> groups;

    public FilterTree(String relation, List<FilterCondition> conditions) {
        this(relation, conditions, Collections.<FilterTree>emptyList());
    }

    public FilterTree(String relation, List<FilterCondition> conditions, List<FilterTree> groups) {
        this.relation = normalizeRelation(relation);
        this.conditions = conditions == null
                ? Collections.<FilterCondition>emptyList()
                : Collections.unmodifiableList(new ArrayList<FilterCondition>(conditions));
        this.groups = groups == null
                ? Collections.<FilterTree>emptyList()
                : Collections.unmodifiableList(new ArrayList<FilterTree>(groups));
    }

    public static FilterTree empty() {
        return new FilterTree("AND", Collections.<FilterCondition>emptyList());
    }

    public String getRelation() {
        return relation;
    }

    public List<FilterCondition> getConditions() {
        return conditions;
    }

    public List<FilterTree> getGroups() {
        return groups;
    }

    public boolean isEmpty() {
        if (!conditions.isEmpty()) {
            return false;
        }
        for (FilterTree group : groups) {
            if (!group.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static FilterTree and(FilterTree original, List<FilterCondition> additionalConditions) {
        FilterTree additional = new FilterTree("AND", additionalConditions);
        if (original == null || original.isEmpty()) {
            return additional;
        }
        if (additional.isEmpty()) {
            return original;
        }
        List<FilterTree> groups = new ArrayList<FilterTree>();
        groups.add(original);
        groups.add(additional);
        return new FilterTree("AND", Collections.<FilterCondition>emptyList(), groups);
    }

    private static String normalizeRelation(String relation) {
        String normalized = relation == null ? "AND" : relation.trim().toUpperCase();
        if (!"AND".equals(normalized) && !"OR".equals(normalized)) {
            throw new IllegalArgumentException("Unsupported filter relation: " + relation);
        }
        return normalized;
    }
}
