package com.yaozizhenjun.uba.interfaces.dto;

import java.util.List;

public class FilterTreeRequest {

    private String relation;
    private List<FilterRequest> conditions;
    private List<FilterTreeRequest> groups;

    public String getRelation() {
        return relation;
    }

    public void setRelation(String relation) {
        this.relation = relation;
    }

    public List<FilterRequest> getConditions() {
        return conditions;
    }

    public void setConditions(List<FilterRequest> conditions) {
        this.conditions = conditions;
    }

    public List<FilterTreeRequest> getGroups() {
        return groups;
    }

    public void setGroups(List<FilterTreeRequest> groups) {
        this.groups = groups;
    }
}
